package org.jkosterlive.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Results on M2 MacBook Pro, November 15th 2025
 * Benchmark                                                      Mode  Cnt   Score    Error  Units
 * IterationObjectsBenchmark.forEachLoopStrings                   avgt    5  41,900 ±  4,010  us/op
 * IterationObjectsBenchmark.forEachLoopSum                       avgt    5  40,015 ±  1,753  us/op
 * IterationObjectsBenchmark.streamIterationStringsForEach        avgt    5  41,778 ±  0,706  us/op
 * IterationObjectsBenchmark.streamIterationStringsStreamForEach  avgt    5  41,719 ±  0,686  us/op
 * IterationObjectsBenchmark.streamIterationSum                   avgt    5  47,014 ± 11,204  us/op
 */
@BenchmarkMode(Mode.AverageTime) // Measure the average time per operation
@OutputTimeUnit(TimeUnit.MICROSECONDS) // Output time in microseconds
@State(Scope.Benchmark) // State is shared across all benchmark threads/runs
@Fork(value = 1) // Number of times to fork a new JVM process
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // JVM Warmup iterations
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // Actual measurement iterations
public class IterationObjectsBenchmark {

	private record Car(int seats, int travelledDistance, String name) {
	}

	// Define the size of the list
	private static final int LIST_SIZE = 100_000;
	private List<Car> data;
	private final Random random = new Random();

	@Setup(Level.Trial)
	public void setup() {
		data = new ArrayList<>(LIST_SIZE);
		for (int i = 0; i < LIST_SIZE; i++) {
			data.add(new Car(random.nextInt(4), random.nextInt(10_000), "Name"));
		}
	}

	@Benchmark
	public void forEachLoopStrings(Blackhole bh) {
		for (Car car : data) {
			bh.consume(car.name);
		}
	}

	@Benchmark
	public void streamIterationStringsForEach(Blackhole bh) {
		data.forEach(car -> bh.consume(car.name));
	}

	@Benchmark
	public void streamIterationStringsStreamForEach(Blackhole bh) {
		data.stream().forEach(car -> bh.consume(car.name));
	}

	@Benchmark
	public void forEachLoopSum(Blackhole bh) {
		int sum = 0;
		for (Car car : data) {
			sum += car.seats();
		}
		bh.consume(sum); // Consume the result to ensure computation isn't optimized out
	}

	@Benchmark
	public void streamIterationSum(Blackhole bh) {
		int sum = data.stream()
				.mapToInt(Car::seats)
				.sum();

		bh.consume(sum);
	}
}