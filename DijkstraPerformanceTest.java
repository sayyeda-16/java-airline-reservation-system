import java.util.*;

public class DijkstraPerformanceTest {

    public static void main(String[] args) {
        AirlineReservationSystem system = new AirlineReservationSystem();
        Random random = new Random();

        // Data storage: Cities, Flights, Execution Time (nanoseconds)
        List<Integer> cityCounts = new ArrayList<>();
        List<Integer> flightCounts = new ArrayList<>();
        List<Long> executionTimes = new ArrayList<>();

        // Test with increasing sizes
        int[] citySizes = {10, 20, 50, 100, 200, 500};
        int numRuns = 100; // Increase number of runs

        for (int numCities : citySizes) {
            system = new AirlineReservationSystem(); // Reset for each test
            // Create cities
            for (int i = 0; i < numCities; i++) {
                system.addCity("City" + i);
            }

            // Create flights (adjust flight count relative to city count)
            int numFlights = numCities * 3; // Example: 3 flights per city
            for (int i = 0; i < numFlights; i++) {
                String source = "City" + random.nextInt(numCities);
                String destination = "City" + random.nextInt(numCities);
                system.addFlight(source, destination, random.nextInt(1000), random.nextInt(24));
            }

            // Time Dijkstra's algorithm (multiple runs and average)
            long totalTime = 0;
            for (int run = 0; run < numRuns; run++) {
                long startTime = System.nanoTime();
                system.findShortestRoute("City0", "City" + (numCities - 1), true); // Find route from first to last
                long endTime = System.nanoTime();
                totalTime += (endTime - startTime);
            }
            long averageTime = totalTime / numRuns;

            // Store data (in nanoseconds)
            cityCounts.add(numCities);
            flightCounts.add(numFlights);
            executionTimes.add(averageTime);

            System.out.println("Cities: " + numCities + ", Flights: " + numFlights + ", Time: " + averageTime + " ns"); //Output in nanoseconds
        }

        // Output data
        System.out.println("\n--- Data for Graph ---");
        System.out.println("Cities, Flights, Execution Time (ns)"); // Output in nanoseconds
        for (int i = 0; i < cityCounts.size(); i++) {
            System.out.println(cityCounts.get(i) + ", " + flightCounts.get(i) + ", " + executionTimes.get(i));
        }
    }
}