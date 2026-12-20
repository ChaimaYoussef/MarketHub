import RentalCard from '../../components/common/RentalCard';
import { DEMO_RENTALS } from '../../utils/demoData';

export default function RentalsPage() {
  return (
    <section className="section container">
      <div className="section-header">
        <h1>C2C Rental Objects</h1>
      </div>
      <div className="grid">
        {DEMO_RENTALS.map((rental) => (
          <RentalCard key={rental.id} rental={rental} />
        ))}
      </div>
    </section>
  );
}
