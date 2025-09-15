# Stocky Assignment - Stock Rewards Management System

A comprehensive Spring Boot application for managing stock rewards with PostgreSQL database, implementing double-entry accounting principles and portfolio valuation.

## Features

### Core Functionality
- **Stock Reward Processing**: Record stock rewards with idempotency using eventId
- **Today's Rewards**: View all stock rewards received today for a user
- **Historical Valuations**: Track INR portfolio values by day
- **User Statistics**: Current portfolio value and today's rewards summary
- **Portfolio Management**: Complete holdings view with current valuations

### Advanced Features
- **Double-Entry Accounting**: Proper ledger entries for all transactions
- **Price Snapshots**: Hourly price updates with mock volatility
- **Scheduled Jobs**: Automated daily valuations and price updates
- **Edge Case Handling**: Duplicate prevention, reversals, rounding consistency
- **Mock Price Service**: Simulates real-world API failures and price volatility

## Tech Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Web** (REST APIs)
- **Spring Data JPA** + Hibernate
- **PostgreSQL** (Production database)
- **Flyway** (Database migrations)
- **Maven** (Build tool)
- **H2** (Test database)

## Project Structure

```
stocky-assignment/
├── src/main/java/com/stocky/
│   ├── controller/          # REST controllers
│   │   ├── RewardController.java
│   │   └── PortfolioController.java
│   ├── service/            # Business logic
│   │   ├── RewardService.java
│   │   ├── PriceService.java
│   │   ├── PortfolioService.java
│   │   ├── LedgerService.java
│   │   ├── PositionService.java
│   │   └── ValuationService.java
│   ├── model/              # JPA entities
│   │   ├── User.java
│   │   ├── Reward.java
│   │   ├── PriceSnapshot.java
│   │   ├── UserPosition.java
│   │   └── DailyUserValuation.java
│   ├── repository/         # Spring Data JPA repositories
│   │   ├── UserRepository.java
│   │   ├── RewardRepository.java
│   │   ├── PriceSnapshotRepository.java
│   │   ├── UserPositionRepository.java
│   │   └── DailyUserValuationRepository.java
│   ├── dto/                # Request/Response DTOs
│   │   ├── RewardRequest.java
│   │   ├── RewardResponse.java
│   │   ├── TodayStockDto.java
│   │   ├── HistoricalInrDto.java
│   │   ├── UserStatsDto.java
│   │   └── PortfolioDto.java
│   ├── exception/          # Exception handling
│   │   └── GlobalExceptionHandler.java
│   └── StockyApplication.java
├── src/main/resources/
│   ├── application.yml     # Application configuration
│   └── db/migration/       # Flyway migrations
│       └── V1__Create_base_schema.sql
├── README.md
└── pom.xml
```

## Database Schema

### Core Tables
- **users**: User information
- **rewards**: Stock reward events (with eventId for idempotency)
- **price_snapshots**: Historical price data
- **user_positions**: Aggregated user stock holdings
- **daily_user_valuation**: Daily portfolio valuations

### Accounting Tables
- **ledger_accounts**: Chart of accounts
- **ledger_entries**: Double-entry ledger transactions

### Advanced Tables
- **corporate_actions**: Stock splits, mergers, delistings

### Key Features
- NUMERIC(18,6) precision for stock quantities
- NUMERIC(18,4) precision for INR amounts  
- Proper indexing for performance
- Foreign key constraints for data integrity
- Unique constraints for idempotency

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+

### Database Setup
1. Install and start PostgreSQL
2. Create database:
```sql
CREATE DATABASE stocky_db;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE stocky_db TO postgres;
```

### Application Setup
1. Clone the repository:
```bash
git clone <repository-url>
cd stocky-assignment
```

2. Update database configuration in `src/main/resources/application.yml` if needed:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/stocky_db
    username: postgres
    password: postgres
```

3. Run Flyway migrations:
```bash
mvn flyway:migrate
```

4. Build and run the application:
```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### 1. POST /api/reward
Record a stock reward for a user.

**Request Body:**
```json
{
  "eventId": "reward_001_20241201",
  "userId": "user123",
  "symbol": "AAPL",
  "quantity": 10.5,
  "reason": "Performance bonus Q4",
  "timestamp": "2024-12-01T10:00:00",
  "metadata": {
    "campaign": "Q4_BONUS",
    "manager": "john.doe"
  }
}
```

**Response:**
```json
{
  "rewardId": 1,
  "eventId": "reward_001_20241201",
  "status": "SUCCESS",
  "userId": "user123",
  "symbol": "AAPL",
  "quantity": 10.5,
  "message": "Reward processed successfully",
  "ledgerEntries": [
    {
      "accountName": "Stock Holdings",
      "debitAmount": 1575.00,
      "creditAmount": 0,
      "description": "Stock reward - AAPL"
    },
    {
      "accountName": "Stock Rewards Revenue", 
      "debitAmount": 0,
      "creditAmount": 1575.00,
      "description": "Stock reward revenue - AAPL"
    }
  ]
}
```

### 2. GET /api/today-stocks/{userId}
Get all stock rewards received today.

**Response:**
```json
[
  {
    "eventId": "reward_001_20241201",
    "symbol": "AAPL",
    "quantity": 10.5,
    "reason": "Performance bonus Q4",
    "timestamp": "2024-12-01T10:00:00",
    "currentPrice": 150.25,
    "currentValue": 1577.625
  }
]
```

### 3. GET /api/historical-inr/{userId}
Get historical INR valuations by day (up to yesterday).

**Response:**
```json
[
  {
    "date": "2024-11-30",
    "totalInrValue": 15750.50
  },
  {
    "date": "2024-11-29", 
    "totalInrValue": 14892.25
  }
]
```

### 4. GET /api/stats/{userId}
Get user statistics including today's rewards and current portfolio value.

**Response:**
```json
{
  "todaySharesBySymbol": {
    "AAPL": 10.5,
    "GOOGL": 2.0
  },
  "currentPortfolioValueInr": 23456.75
}
```

### 5. GET /api/portfolio/{userId}
Get complete portfolio with current holdings and valuations.

**Response:**
```json
{
  "userId": "user123",
  "totalValueInr": 23456.75,
  "holdings": [
    {
      "symbol": "AAPL",
      "quantity": 25.5,
      "currentPrice": 150.25,
      "currentValue": 3831.375,
      "avgCostBasis": 145.00,
      "unrealizedGainLoss": 133.875
    },
    {
      "symbol": "GOOGL",
      "quantity": 8.0,
      "currentPrice": 2450.50,
      "currentValue": 19604.00,
      "avgCostBasis": 2400.00,
      "unrealizedGainLoss": 404.00
    }
  ]
}
```

## Example Usage

### Using cURL

1. **Create a reward:**
```bash
curl -X POST http://localhost:8080/api/reward \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "reward_001_20241201",
    "userId": "user123", 
    "symbol": "AAPL",
    "quantity": 10.5,
    "reason": "Performance bonus Q4",
    "timestamp": "2024-12-01T10:00:00"
  }'
```

2. **Get today's stocks:**
```bash
curl http://localhost:8080/api/today-stocks/user123
```

3. **Get historical valuations:**
```bash
curl http://localhost:8080/api/historical-inr/user123
```

4. **Get user stats:**
```bash
curl http://localhost:8080/api/stats/user123
```

5. **Get portfolio:**
```bash
curl http://localhost:8080/api/portfolio/user123
```

## Edge Cases Handled

### 1. Duplicate Rewards
- Uses eventId with unique database constraint
- Returns CONFLICT status for duplicates
- Idempotent API behavior

### 2. Stock Reversals
- Support for reversal transactions
- References original eventId
- Proper position adjustments

### 3. Price Service Failures
- Mock service simulates 10% failure rate
- Falls back to last known prices
- Marks prices as "stale" when falling back

### 4. Rounding Consistency
- NUMERIC precision for all calculations
- Consistent HALF_UP rounding mode
- Proper decimal scale handling

### 5. Corporate Actions
- Database schema supports splits/mergers
- Framework for processing adjustments
- Historical data preservation

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn integration-test
```

### Manual Testing
1. Start the application
2. Use the provided cURL examples
3. Check database state directly
4. Verify scheduled jobs in logs

## Monitoring and Logging

- Comprehensive logging at DEBUG/INFO levels
- Database query logging enabled
- Exception handling with proper HTTP status codes
- Structured error responses

## Performance Considerations

- Database indexing on frequently queried columns
- Proper pagination for large datasets (can be added)
- Connection pooling with HikariCP
- Scheduled job performance monitoring

## Future Enhancements

1. **Authentication & Authorization**
   - JWT-based user authentication
   - Role-based access control

2. **Advanced Analytics**
   - Portfolio performance metrics
   - Risk analysis and reporting

3. **Real Price Integration**
   - External market data providers
   - Real-time price streaming

4. **Audit Trail**
   - Complete transaction history
   - Compliance reporting

5. **Microservices**
   - Split into separate services
   - Message queue integration

## Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes with tests
4. Submit pull request

## Frontend Development

The project includes a React frontend built with Vite and Tailwind CSS.

### Frontend Setup
1. Install Node.js dependencies:
```bash
npm install
```

2. Start the frontend development server:
```bash
npm run dev
```

The frontend will be available at `http://localhost:3000` and will proxy API requests to the Spring Boot backend at `http://localhost:8080`.

### Frontend Features
- **Dashboard**: Overview of portfolio value, today's rewards, and statistics
- **Add Reward**: Form to create new stock rewards with validation
- **Portfolio**: Complete holdings view with current valuations and gain/loss
- **Historical Chart**: Visual representation of portfolio value over time
- **Responsive Design**: Works on desktop, tablet, and mobile devices
- **Real-time Updates**: Automatically refreshes data when switching users

### Frontend Tech Stack
- **React 18** with hooks and functional components
- **Vite** for fast development and building
- **Tailwind CSS** for styling and responsive design
- **Axios** for API communication
- **Lucide React** for icons
- **Custom UI Components** for consistent design

### Frontend Structure
```
src/
├── components/
│   ├── ui/                 # Reusable UI components
│   ├── Dashboard.jsx       # Main dashboard view
│   ├── RewardForm.jsx      # Create reward form
│   ├── Portfolio.jsx       # Portfolio holdings view
│   ├── HistoricalChart.jsx # Historical data visualization
│   └── Header.jsx          # App header with user selection
├── services/
│   └── api.js             # API service layer
├── App.jsx                # Main app component
├── main.jsx              # React entry point
└── index.css             # Global styles and Tailwind
```

### Development Workflow
1. Start the Spring Boot backend: `mvn spring-boot:run`
2. Start the React frontend: `npm run dev`
3. Open `http://localhost:3000` in your browser
4. The frontend will automatically proxy API calls to the backend

### Building for Production
```bash
npm run build
```

This creates a `dist/` folder with optimized static files that can be served by any web server.

## License

This project is licensed under the MIT License.