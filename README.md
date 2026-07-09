# NEM12 → meter_readings

## Running it

```
./gradlew run --args="path/to/input.nem12 path/to/output.sql [batchSize]"
```

`batchSize` (default `1000`) controls how many rows go into each `INSERT` statement.

