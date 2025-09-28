/* Airline Reservation System - Final Project - Data Structures - SOFE 2715U
 - By Sayyeda Faruqui, Eesha Razia, Rabab Raza.
 - Models flight routes as a graph (vertices: cities, edges: flights).
 - Implements Dijkstra's Algorithm for shortest path (finding the cheapest/fastest route).
 - Uses a priority queue to manage seat bookings.
 */

import java.util.*;

class Flight {
    String destination; // Destination city of the flight
    int cost;          // Cost of the flight
    int time;          // Duration of the flight in hours
    int seatsAvailable; // Number of seats available on the flight

    public Flight(String destination, int cost, int time, int seatsAvailable) {
        this.destination = destination; // Assign the destination
        this.cost = cost;              // Assign the cost
        this.time = time;              // Assign the time
        this.seatsAvailable = seatsAvailable; // Assign the seat availability
    }
}

class City {
    String name;       // Name of the city
    List<Flight> flights; // List of flights departing from this city

    public City(String name) {
        this.name = name;          // Assign the city name
        this.flights = new ArrayList<>(); // Initialize the flights list
    }

    public void addFlight(Flight flight) {
        this.flights.add(flight); // Add a flight to the city's flight list
    }
}

class Route {
    List<String> cities; // List of cities in the route
    List<Flight> flightsTaken; // Store the actual flights taken
    int totalCost;       // Total cost of the route
    int totalTime;       // Total time of the route in hours

    public Route() {
        this.cities = new ArrayList<>(); // Initialize the list of cities
        this.flightsTaken = new ArrayList<>(); // Initialize the flight list
        this.totalCost = 0;              // Initialize the total cost to 0
        this.totalTime = 0;              // Initialize the total time to 0
    }

    public void addCity(String city, int cost, int time, Flight flight) {
        this.cities.add(city); // Add a city to the route
        this.totalCost += cost; // Add the cost of the flight segment to the total cost
        this.totalTime += time; // Add the time of the flight segment to the total time
        if (flight != null) {
            this.flightsTaken.add(flight); // Add the flight to the list
        }
    }

    public String toString() { // Modify toString to print Route information
        return "Route: " + cities + ", Total Cost: $" + totalCost + ", Total Time: " + totalTime + " hours"; // Return a string representation of the route
    }
}

class AirlineReservationSystem {
    final private Map<String, City> cities = new HashMap<>(); // Map to store cities and their corresponding City objects
    final private PriorityQueue<Booking> bookings = new PriorityQueue<>(Comparator.comparingInt(Booking::getPriority)); // Priority queue for bookings, sorted by priority

    public void addCity(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) { // Check if the city name is null or empty
            System.out.println("Error: City name cannot be empty."); // Print an error message if the city name is invalid
            return; // Exit the method
        }
        if (!cities.containsKey(cityName)) { // Check if the city already exists in the map
            cities.put(cityName, new City(cityName)); // Add the city to the map if it doesn't exist
        } else {
            System.out.println("City already exists."); // Print a message if the city already exists
        }
    }

    public void addFlight(String source, String destination, int cost, int time) {
        if (!cities.containsKey(source) || !cities.containsKey(destination)) { // Check if the source or destination city exists
            System.out.println("Source or destination city not found."); // Print an error message if the cities are not found
            return; // Exit the method
        }
        if (cost < 0 || time < 0) { // Check if the cost or time is invalid
            System.out.println("Invalid flight details."); // Print an error message if the flight details are invalid
            return; // Exit the method
        }

        Random random = new Random(); // Create a Random object for generating random numbers
        int seatsAvailable = random.nextInt(121); // Generate a random number between 0 and 120 (inclusive) for seats available
        cities.get(source).addFlight(new Flight(destination, cost, time, seatsAvailable)); // Add the flight to the source city's flight list
    }

    public Route findShortestRoute(String start, String end, boolean useCost) {
        if (!cities.containsKey(start) || !cities.containsKey(end)) { // Check if the start and end cities exist
            System.out.println("Invalid start or end city."); // Print an error message if they don't
            return null; // Return null to indicate no route found
        }

        Map<String, Integer> distances = new HashMap<>(); // Map to store the shortest distance to each city
        Map<String, CityDistance> previous = new HashMap<>(); // Map to store the previous city in the shortest route
        PriorityQueue<CityDistance> queue = new PriorityQueue<>(Comparator.comparingInt(CityDistance::getDistance)); // Priority queue to hold cities to visit, sorted by distance

        for (String city : cities.keySet()) { // Initialize distances to all cities as infinity
            distances.put(city, Integer.MAX_VALUE);
        }
        distances.put(start, 0); // Set the distance from the start city to itself to 0
        queue.add(new CityDistance(start, 0, null, 0, 0)); // Add the start city to the queue (Modified)

        while (!queue.isEmpty()) { // Loop until the queue is empty
            CityDistance current = queue.poll(); // Get the city with the shortest distance from the queue
            String currentCityName = current.cityName; // Get the name of the current city

            if (currentCityName.equals(end)) { // Check if the current city is the end city
                break; // If it is, exit the loop
            }

            City currentCity = cities.get(currentCityName); // Get the City object for the current city
            if (currentCity != null && currentCity.flights != null) { // Check if the city and its flights exist
                for (Flight flight : currentCity.flights) { // Iterate through the flights from the current city
                    if (flight != null) { // Check if the flight is not null
                        int newDistance = distances.get(currentCityName) + (useCost ? flight.cost : flight.time); // Calculate the new distance to the destination city
                        if (newDistance < distances.get(flight.destination)) { // Check if the new distance is shorter than the current shortest distance
                            distances.put(flight.destination, newDistance); // Update the shortest distance to the destination city
                            previous.put(flight.destination, new CityDistance(currentCityName, newDistance, currentCityName, flight.cost, flight.time)); // Update the previous city
                            queue.add(new CityDistance(flight.destination, newDistance, currentCityName, flight.cost, flight.time)); // Add the destination city to the queue
                        }
                    }
                }
            }
        }

        if (!distances.containsKey(end) || distances.get(end) == Integer.MAX_VALUE) { // Check if a route to the end city was found
            System.out.println("No route found between " + start + " and " + end + "."); // Print a message if no route was found
            return null; // Return null to indicate no route
        }

        Route route = new Route();
        String current = end;

        while (current != null) {
            if (previous.containsKey(current)) {
                CityDistance prevInfo = previous.get(current);
                route.addCity(current, prevInfo.costFromPrevious, prevInfo.timeFromPrevious, prevInfo.flightTaken); // Store the flight
                current = prevInfo.previousCity;
            } else {
                route.addCity(current, 0, 0, null); // For the start city, no flight
                current = null;
            }
        }
        Collections.reverse(route.cities);
        Collections.reverse(route.flightsTaken); // Correct the order of flights
        return route;
    }

    public void bookSeat(String passengerName, String startDestination, String finalDestination, int priority, boolean useCost) {
        if (passengerName == null || passengerName.trim().isEmpty() || startDestination == null || startDestination.trim().isEmpty() || finalDestination == null || finalDestination.trim().isEmpty()) {
            System.out.println("Invalid input.");
            return;
        }

        if (!cities.containsKey(startDestination) || !cities.containsKey(finalDestination)) {
            System.out.println("Invalid start or final destination.");
            return;
        }

        Route route = findShortestRoute(startDestination, finalDestination, useCost);
        if (route == null) {
            System.out.println("No route found between " + startDestination + " and " + finalDestination + ".");
            return;
        }

        List<String> citiesInRoute = route.cities;

        Route finalRoute = new Route();
        if (processBookingAndCheckAvailability(citiesInRoute, finalRoute)) {
            finalRoute.addCity(finalDestination, 0, 0, null); // No flight to final destination
            bookings.add(new Booking(passengerName, finalRoute, priority));
            System.out.println("Booking successful for " + passengerName + " from " + startDestination + " to " + finalDestination + " (Priority: " + priority + ").");
        } else {
            System.out.println("Booking failed. No seats available for the entire route or invalid route.");
        }
    }

    private boolean processBookingAndCheckAvailability(List<String> citiesInRoute, Route finalRoute) {
        for (int i = 0; i < citiesInRoute.size() - 1; i++) {
            String source = citiesInRoute.get(i);
            String dest = citiesInRoute.get(i + 1);

            Flight flight = getFlight(source, dest);
            if (flight == null || flight.seatsAvailable <= 0) {
                return false;
            }

            flight.seatsAvailable--;
            finalRoute.addCity(source, flight.cost, flight.time, flight); // Pass the flight
        }
        return true;
    }

    private Flight getFlight(String source, String destination) {
        City sourceCity = cities.get(source);
        if (sourceCity == null || sourceCity.flights == null) {
            return null;
        }
        for (Flight f : sourceCity.flights) {
            if (f.destination.equals(destination)) {
                return f;
            }
        }
        return null;
    }

    public void processBookings() {
        while (!bookings.isEmpty()) {
            Booking booking = bookings.poll();
            System.out.println("Processing booking for " + booking.passengerName + " on route " + booking.getRoute().toString() + " (Priority: " + booking.priority + ")");
        }
    }

    private static class CityDistance {
        String cityName; // Name of the city
        int distance; // Distance from the start city
        String previousCity; // Previous city in the shortest path
        int costFromPrevious; // Cost from previous city
        int timeFromPrevious; // Time from previous city
        Flight flightTaken; // Store the flight taken

        public CityDistance(String cityName, int distance, String previousCity, int costFromPrevious, int timeFromPrevious) {
            this.cityName = cityName; // Assign city name
            this.distance = distance; // Assign distance
            this.previousCity = previousCity; // Assign previous city
            this.costFromPrevious = costFromPrevious; // Assign cost from previous
            this.timeFromPrevious = timeFromPrevious; // Assign time from previous
            this.flightTaken = null; // Initially null
        }

        public int getDistance() {
            return distance; // Return the distance
        }
    }

    private static class Booking {
        String passengerName; // Name of the passenger
        Route route; // Route of the booking
        int priority; // Priority of the booking

        public Booking(String passengerName, Route route, int priority) {
            this.passengerName = passengerName; // Assign passenger name
            this.route = route; // Assign route
            this.priority = priority; // Assign priority
        }

        public Route getRoute() {
            return route; // Return the route
        }

        public int getPriority() {
            return priority; // Return the priority
        }
    }

    public static void main(String[] args) {
        AirlineReservationSystem system = new AirlineReservationSystem();
        Scanner scanner = new Scanner(System.in);

        // Pre-populate with some initial data for easier testing (include double flights to test Dijkstra's Algorithm)
        system.addCity("New York");
        system.addCity("London");
        system.addCity("Tokyo");
        system.addCity("Paris");
        system.addCity("Sydney");

        system.addFlight("New York", "London", 500, 7);
        system.addFlight("New York", "London", 650, 6);
        system.addFlight("London", "Tokyo", 800, 12);
        system.addFlight("London", "Tokyo", 900, 11);
        system.addFlight("New York", "Paris", 600, 8);
        system.addFlight("Paris", "Sydney", 1200, 15);
        system.addFlight("Tokyo", "Sydney", 1000, 14);
        system.addFlight("London", "Paris", 300, 5);
        system.addFlight("London", "Paris", 350, 4);
        system.addFlight("New York", "Tokyo", 1100, 16);
        system.addFlight("New York", "Tokyo", 1200, 15);

        while (true) {
            System.out.println("\nAirline Reservation System Menu:");
            System.out.println("1. Add City");
            System.out.println("2. Add Flight");
            System.out.println("3. Find Shortest Route by Cost");
            System.out.println("4. Find Shortest Route by Time");
            System.out.println("5. Book Seat");
            System.out.println("6. Process Bookings");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    String cityName = getStringInput(scanner, "Enter city name: ");
                    system.addCity(cityName);
                    break;
                case 2:
                    String source = getStringInput(scanner, "Enter source city: ");
                    String destination = getStringInput(scanner, "Enter destination city: ");
                    int cost = getIntInput(scanner, "Enter cost (in CAD): ");
                    int time = getIntInput(scanner, "Enter time (in hours): ");
                    system.addFlight(source, destination, cost, time);
                    break;
                case 3:
                    String start = getStringInput(scanner, "Enter start city: ");
                    String end = getStringInput(scanner, "Enter end city: ");
                    Route costRoute = system.findShortestRoute(start, end, true);
                    if (costRoute != null) {
                        System.out.println(costRoute);
                    }
                    break;
                case 4:
                    String timeStart = getStringInput(scanner, "Enter start city: ");
                    String timeEnd = getStringInput(scanner, "Enter end city: ");
                    Route timeRoute = system.findShortestRoute(timeStart, timeEnd, false);
                    if (timeRoute != null) {
                        System.out.println(timeRoute);
                    } else {
                        System.out.println("Route not found.");
                    }
                    break;
                case 5:
                    String passengerName = getStringInput(scanner, "Enter passenger name: ");
                    String startDestination = getStringInput(scanner, "Enter start destination: ");
                    String finalDestination = getStringInput(scanner, "Enter final destination: ");
                    int priority = getIntInput(scanner, "Enter priority: ");
                    System.out.println("Choose route based on: 1. Cost, 2. Time");
                    int routeChoice = getIntInput(scanner, "Enter choice: ");
                    boolean useCost = routeChoice == 1;
                    system.bookSeat(passengerName, startDestination, finalDestination, priority, useCost);
                    break;
                case 6:
                    System.out.println("Processing Bookings:");
                    system.processBookings();
                    break;
                case 7:
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static String getStringInput(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int getIntInput(Scanner scanner, String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter an integer.");
                scanner.nextLine();
            }
        }
    }
}