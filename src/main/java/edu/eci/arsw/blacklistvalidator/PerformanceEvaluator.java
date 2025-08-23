package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 * Performance evaluation class for Part III - Testing different thread configurations
 * Tests the performance of BlackList validation with different numbers of threads
 * @author student
 */
public class PerformanceEvaluator {
    
    private static final String DISPERSED_IP = "202.24.34.55"; // IP with dispersed blacklist entries
    private static final String CLEAN_IP = "212.24.24.55";     // IP not in any blacklist
    private static final String MALICIOUS_IP = "200.24.34.55"; // IP found quickly in first servers
    
    public static void main(String[] args) {
        PerformanceEvaluator evaluator = new PerformanceEvaluator();
        
        // Get number of available processors
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("=".repeat(80));
        System.out.println("PERFORMANCE EVALUATION - BLACK LIST VALIDATOR");
        System.out.println("=".repeat(80));
        System.out.println("Available CPU cores: " + cores);
        System.out.println("Test IP addresses:");
        System.out.println("- Dispersed IP (found in scattered lists): " + DISPERSED_IP);
        System.out.println("- Clean IP (not in any list): " + CLEAN_IP);
        System.out.println("- Malicious IP (found quickly): " + MALICIOUS_IP);
        System.out.println("=".repeat(80));
        
        // Test configurations as specified in Part III
        int[] threadConfigurations = {
            1,              // 1. Un solo hilo
            cores,          // 2. Tantos hilos como núcleos de procesamiento
            cores * 2,      // 3. Tantos hilos como el doble de núcleos de procesamiento
            50,             // 4. 50 hilos
            100             // 5. 100 hilos
        };
        
        // Test each IP with all thread configurations
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TESTING DISPERSED IP: " + DISPERSED_IP);
        System.out.println("=".repeat(50));
        evaluator.runPerformanceTests(DISPERSED_IP, threadConfigurations);
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TESTING CLEAN IP: " + CLEAN_IP);
        System.out.println("=".repeat(50));
        evaluator.runPerformanceTests(CLEAN_IP, threadConfigurations);
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TESTING MALICIOUS IP: " + MALICIOUS_IP);
        System.out.println("=".repeat(50));
        evaluator.runPerformanceTests(MALICIOUS_IP, threadConfigurations);
        
        // Summary and performance analysis
        System.out.println("\n" + "=".repeat(80));
        System.out.println("PERFORMANCE ANALYSIS SUMMARY");
        System.out.println("=".repeat(80));
        evaluator.printAnalysis(cores);
    }
    
    /**
     * Run performance tests for a given IP with different thread configurations
     */
    private void runPerformanceTests(String ipAddress, int[] threadConfigurations) {
        HostBlackListsValidator validator = new HostBlackListsValidator();
        
        System.out.printf("%-12s %-15s %-15s %-10s%n", "Threads", "Time (ms)", "Speedup", "Efficiency");
        System.out.println("-".repeat(60));
        
        long baselineTime = 0;
        
        for (int threadCount : threadConfigurations) {
            // Warm up JVM
            for (int i = 0; i < 3; i++) {
                validator.checkHost(ipAddress, threadCount);
            }
            
            // Measure performance - run multiple times and take average
            long totalTime = 0;
            int runs = 5;
            
            for (int run = 0; run < runs; run++) {
                // Force garbage collection before each run
                System.gc();
                
                long startTime = System.currentTimeMillis();
                List<Integer> result = validator.checkHost(ipAddress, threadCount);
                long endTime = System.currentTimeMillis();
                
                totalTime += (endTime - startTime);
                
                // Print detailed result for first run
                if (run == 0) {
                    System.out.printf("   Found in %d blacklists: %s%n", 
                        result.size(), 
                        result.size() > 10 ? result.subList(0, 10) + "..." : result);
                }
            }
            
            long averageTime = totalTime / runs;
            
            // Calculate speedup and efficiency
            if (threadCount == 1) {
                baselineTime = averageTime;
            }
            
            double speedup = baselineTime > 0 ? (double) baselineTime / averageTime : 1.0;
            double efficiency = speedup / threadCount * 100;
            
            System.out.printf("%-12d %-15d %-15.2fx %-10.1f%%%n", 
                threadCount, averageTime, speedup, efficiency);
        }
        System.out.println();
    }
    
    /**
     * Print performance analysis based on results
     */
    private void printAnalysis(int cores) {
        System.out.println("OBSERVATIONS AND ANALYSIS:");
        System.out.println();
        
        System.out.println("1. THREAD SCALING ANALYSIS:");
        System.out.println("   - 1 thread: Baseline performance (sequential execution)");
        System.out.printf("   - %d threads: Optimal for CPU-bound tasks (matches CPU cores)%n", cores);
        System.out.printf("   - %d threads: May show diminishing returns due to context switching%n", cores * 2);
        System.out.println("   - 50 threads: Likely to show decreased performance due to overhead");
        System.out.println("   - 100 threads: Significant overhead, poor performance expected");
        System.out.println();
        
        System.out.println("2. EXPECTED PATTERNS:");
        System.out.println("   - Dispersed IP: Best demonstrates parallel benefits (searches all lists)");
        System.out.println("   - Clean IP: Similar pattern but searches entire space");
        System.out.println("   - Malicious IP: Limited parallel benefit (early termination)");
        System.out.println();
        
        System.out.println("3. AMDAHL'S LAW IMPLICATIONS:");
        System.out.println("   - Theoretical speedup limited by sequential portions");
        System.out.println("   - Optimal thread count typically matches CPU cores");
        System.out.println("   - Excessive threads cause context switching overhead");
        System.out.println();
        
        System.out.println("4. MEMORY AND CPU MONITORING:");
        System.out.println("   - Monitor with jVisualVM during execution");
        System.out.println("   - Observe CPU utilization patterns");
        System.out.println("   - Watch for memory allocation patterns");
        System.out.println();
        
        System.out.println("To run with jVisualVM monitoring:");
        System.out.println("1. Start jVisualVM");
        System.out.println("2. Run: java -cp target/classes edu.eci.arsw.blacklistvalidator.PerformanceEvaluator");
        System.out.println("3. Attach jVisualVM to the Java process");
        System.out.println("4. Monitor CPU and Memory tabs during execution");
    }
}