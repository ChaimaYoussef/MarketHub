export default function RentalCard({ rental }) {
  return (
    <article className="card">
      <div className="card-image">{rental.icon}</div>
      <div className="card-body">
        <span className="badge badge-rental">C2C Rental</span>
        <h3 className="card-title">{rental.title}</h3>
        <p className="card-meta">
          {rental.owner} &middot; {rental.location}
        </p>
        <div className="card-footer">
          <span className="price">&euro;{rental.dailyRate.toFixed(2)}/day</span>
          <button className="btn btn-outline">Reserve</button>
        </div>
      </div>
    </article>
  );
}
