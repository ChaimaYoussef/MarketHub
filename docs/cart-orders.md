# MarketHub — Module Cart & Order

## 1. Vue d'ensemble

Ce module couvre :
- **Panier persistant (`com.markethub.cart`)** : un panier unique par utilisateur authentifié, vérification du stock disponible, calcul des sous-totaux et du total côté serveur (`BigDecimal`).
- **Commandes (`com.markethub.order`)** : création à partir du panier avec snapshot des prix/titres/boutiques, cycle de vie `PENDING_PAYMENT` → `PAID` ou `CANCELLED`, consultation acheteur & vendeur, et protection anti-survente par verrou pessimiste + décrémentation atomique.

## 2. Cycle de vie des commandes & Intégration Stripe

```text
Panier ──(POST /api/v1/orders)──► PENDING_PAYMENT ──(Webhook Stripe vérifié)──► PAID (stock décrémenté)
                                        │
                                        └──(POST /api/v1/orders/{id}/cancel)──► CANCELLED
```

- **Aucune donnée bancaire** n'est stockée dans PostgreSQL (seul l'identifiant de corrélation `external_payment_id` est conservé).
- **La création de commande ne confirme jamais le paiement** et **ne décrémente pas le stock**.
- **Aucun faux endpoint de paiement** n'est exposé.
- Les méthodes internes `OrderService.confirmPaymentFromVerifiedWebhook(orderId, externalPaymentId)` et `OrderService.recordPaymentFailure(orderId, reason)` sont prêtes à être appelées **exclusivement** par le futur webhook Stripe vérifié (module `payment`).

## 3. Stratégie de concurrence (anti-survente)

1. Les lignes `products` concernées sont verrouillées via `SELECT ... FOR UPDATE` (`LockModeType.PESSIMISTIC_WRITE`) dans un ordre croissant d'identifiant (`productId ASC`) pour éviter les *deadlocks*.
2. Lors de la confirmation du paiement, la décrémentation utilise une requête SQL atomique conditionnelle :
   ```sql
   UPDATE products
   SET stock_quantity = stock_quantity - :quantity
   WHERE id = :productId AND stock_quantity >= :quantity
   ```
3. Si `updatedRows == 0`, une `InsufficientStockException` (`409 Conflict`) est levée et la transaction est annulée.
4. La confirmation par webhook est **idempotente** si Stripe renvoie deux fois le même événement `external_payment_id`.

## 4. Endpoints REST

### Cart (`/api/v1/cart`) — Authentifié (propriétaire uniquement)
| Méthode | Chemin | Description |
| --- | --- | --- |
| `GET` | `/api/v1/cart` | Consulter son panier |
| `POST` | `/api/v1/cart/items` | Ajouter un produit (`productId`, `quantity`) |
| `PUT` | `/api/v1/cart/items/{itemId}` | Modifier la quantité |
| `DELETE` | `/api/v1/cart/items/{itemId}` | Supprimer un article |
| `DELETE` | `/api/v1/cart` | Vider le panier |

### Orders (`/api/v1/orders`) — Authentifié
| Méthode | Chemin | Accès | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/orders` | Utilisateur connecté | Créer une commande depuis le panier (`PENDING_PAYMENT`) |
| `GET` | `/api/v1/orders` | Acheteur | Historique « Mes commandes » (paginé) |
| `GET` | `/api/v1/orders/seller` | `SELLER`, `ADMIN` | Commandes de la/les boutique(s) du vendeur (`?shopId=` optionnel) |
| `GET` | `/api/v1/orders/{id}` | Acheteur, vendeur concerné ou `ADMIN` | Détails d'une commande |
| `POST` | `/api/v1/orders/{id}/cancel` | Acheteur ou `ADMIN` | Annuler une commande en `PENDING_PAYMENT` |
