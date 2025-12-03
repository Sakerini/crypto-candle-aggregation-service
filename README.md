# Candle Aggregation Service

A Java Spring Boot microservice that listens to a continuous stream of bid/ask market data, aggregates this data into candlestick (OHLC) chart format, and exposes a history API to provide this data to frontend charting libraries.

## Project Overview

This service implements a real-time market data processing system that:
- Ingests simulated bid/ask market events for multiple cryptocurrency symbols
- Aggregates events into OHLC (Open, High, Low, Close) candles at multiple time intervals
- Stores candle data in-memory for fast access
- Provides a REST API endpoint for retrieving historical candle data

## Technical Stack

- **Java 21**
- **Spring Boot 3.2.0**
- **Maven** 
- **JUnit 5** 
- **Lombok**

## Architecture

### Components

1. **Market Data Generator**: Simulates real-time market data for multiple symbols (BTC-USD, ETH-USD, SOL-USD)
2. **Candle Aggregation Service**: Processes bid/ask events and aggregates them into candles
3. **In-Memory Repository**: Stores candles using thread-safe concurrent data structures
4. **REST Controller**: Exposes HTTP endpoints for candle history retrieval
5. **Health Controller**: Provides service health information

### Supported Intervals

- 1 second (1s)
- 5 seconds (5s) 
- 1 minute (1m)
- 15 minutes (15m)
- 1 hour (1h)

## API Endpoints

### Get Candle History

```
GET /history?symbol={symbol}&interval={interval}&from={from}&to={to}
```

Parameters:
- `symbol`: Trading pair symbol (e.g., BTC-USD)
- `interval`: Time interval (1s, 5s, 1m, 15m, 1h)
- `from`: Start timestamp in UNIX seconds
- `to`: End timestamp in UNIX seconds

Example Request:
```
GET /history?symbol=BTC-USD&interval=1m&from=1620000000&to=1620000600
```

Example Response:
```json
{
  "s": "ok",
  "t": [1620000000, 1620000060],
  "o": [29500.5, 29501.0],
  "h": [29510.0, 29505.0],
  "l": [29490.0, 29500.0],
  "c": [29505.0, 29502.0],
  "v": [10, 8]
}
```

### Health Check

```
GET /health/custom
```

Returns service health information including storage statistics.

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven 3.6 or higher

### Build and Run

```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

The service will start on port 8080 by default.

### Running Tests

```bash
# Run all tests
mvn test

```

## Design Decisions and Trade-offs

### 1. In-Memory Storage
- **Decision**: Used ConcurrentHashMap with ConcurrentSkipListMap for thread-safe, time-ordered storage
- **Trade-off**: Fast access but limited by available memory and data is lost on restart
- **Alternative**: consider external DB for persistence

### 2. Synthetic Volume
- **Decision**: Volume represents tick count rather than actual trading volume
- **Trade-off**: Simpler implementation but less realistic market data
- **Alternative**: Could enhance to track actual bid/ask sizes

### 3. Candle Closure Strategy
- **Decision**: Candles are closed when a new event arrives after the candle period ends
- **Trade-off**: Slight delay in candle availability but simpler implementation
- **Alternative**: Could use scheduled tasks for precise time-based closure

### 4. Fixed Symbol Set
- **Decision**: Hardcoded three cryptocurrency pairs for simulation
- **Trade-off**: Simpler testing but less flexible
- **Alternative**: Make symbols configurable via properties or API

## Assumptions

1. **Time Alignment**: Candles are aligned to epoch time boundaries (e.g., 1-minute candles start at :00 seconds)
2. **Price Calculation**: Mid-price (average of bid and ask) is used for OHLC calculations
3. **Concurrent Access**: The service handles multiple concurrent requests and event processing
4. **Memory Management**: No automatic cleanup of old data (could be added with scheduled tasks)

## Future Enhancements

1. **Persistence Layer**: Add database support for historical data storage
2. **WebSocket Support**: Stream real-time candle updates to clients
3. **Configurable Symbols**: Dynamic symbol management via API
4. **Data Retention Policy**: Automatic cleanup of old candles
5. **Metrics and Monitoring**: Add Micrometer metrics for performance monitoring
6. **External Data Sources**: Integration with real market data feeds

## Performance Considerations

- The service can handle high-frequency updates (multiple per second per symbol)
- Candle aggregation is lock-optimized to minimize contention
- REST API responses are generated efficiently from pre-aggregated data
- Memory usage grows linearly with the number of stored candles