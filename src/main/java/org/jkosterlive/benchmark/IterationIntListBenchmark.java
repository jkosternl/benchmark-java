package org.jkosterlive.benchmark;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.AverageTime) // Measure the average time per operation
@OutputTimeUnit(TimeUnit.MICROSECONDS) // Output time in microseconds
@State(Scope.Benchmark) // State is shared across all benchmark threads/runs
@Fork(value = 1) // Number of times to fork a new JVM process
@Warmup(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS) // JVM Warmup iterations
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS) // Actual measurement iterations
public class IterationIntListBenchmark {

	// Define the size of the list
	private static final int LIST_SIZE = 100_000;
	private List<Integer> data;

	@Setup(Level.Trial)
	public void setup() {
		data = new ArrayList<>(LIST_SIZE);
		for (int i = 0; i < LIST_SIZE; i++) {
			data.add(i);
		}
	}

	/**
	 * Benchmarks the enhanced for-each loop (Iterator-based for Collections).
	 * @param bh The Blackhole prevents dead code elimination.
	 */
	@Benchmark
	public void forEachLoop(Blackhole bh) {
		int sum = 0;
		for (int x : data) {
			sum += x;
		}
		bh.consume(sum); // Consume the result to ensure computation isn't optimized out
	}

	/**
	 * Benchmarks the sequential Stream iteration using forEach.
	 * @param bh The Blackhole prevents dead code elimination.
	 */
	@Benchmark
	public void streamIteration(Blackhole bh) {
		// Stream operations are generally meant to be stateless,
		// so we use a reduce operation to get a result.
		int sum = data.stream()
				.mapToInt(Integer::intValue) // Optional: avoid autoboxing overhead within the stream
				.sum();

		bh.consume(sum);
	}
}