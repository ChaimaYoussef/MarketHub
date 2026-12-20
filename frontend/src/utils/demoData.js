// Demonstration data for the initial frontend preview only.
// Not connected to the Spring Boot backend yet.

export const DEMO_CATEGORIES = [
  { id: 1, name: 'Electronics', icon: '💻' },
  { id: 2, name: 'Tools & DIY', icon: '🛠️' },
  { id: 3, name: 'Photography', icon: '📷' },
  { id: 4, name: 'Sports & Outdoors', icon: '🚴' },
  { id: 5, name: 'Home & Garden', icon: '🏡' },
  { id: 6, name: 'Audio & Music', icon: '🎧' },
];

export const DEMO_PRODUCTS = [
  {
    id: 101,
    title: 'Wireless Noise-Cancelling Headphones',
    shop: 'VoltTech Store',
    category: 'Audio & Music',
    price: 189.99,
    icon: '🎧',
  },
  {
    id: 102,
    title: 'Mechanical Gaming Keyboard',
    shop: 'Nova Electronics',
    category: 'Electronics',
    price: 94.5,
    icon: '⌨️',
  },
  {
    id: 103,
    title: '4K Action Camera Kit',
    shop: 'LensCraft Official',
    category: 'Photography',
    price: 249.0,
    icon: '📷',
  },
  {
    id: 104,
    title: 'Smart Fitness Watch Pro',
    shop: 'PeakGear Shop',
    category: 'Sports & Outdoors',
    price: 149.0,
    icon: '⌚',
  },
];

export const DEMO_RENTALS = [
  {
    id: 201,
    title: 'Bosch Cordless Hammer Drill',
    owner: 'Marc D.',
    location: 'Lyon',
    dailyRate: 18.0,
    deposit: 80.0,
    icon: '🛠️',
  },
  {
    id: 202,
    title: 'Canon EOS Mirror-less Camera',
    owner: 'Sophie L.',
    location: 'Paris',
    dailyRate: 42.0,
    deposit: 250.0,
    icon: '📸',
  },
  {
    id: 203,
    title: 'Electric Mountain Bike',
    owner: 'Karim B.',
    location: 'Bordeaux',
    dailyRate: 35.0,
    deposit: 200.0,
    icon: '🚲',
  },
  {
    id: 204,
    title: '4-Person Camping Tent',
    owner: 'Claire M.',
    location: 'Toulouse',
    dailyRate: 15.0,
    deposit: 60.0,
    icon: '⛺',
  },
];
