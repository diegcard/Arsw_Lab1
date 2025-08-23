package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 * Enhanced test program that tests the blacklist validator with multiple
 * thread configurations and different IP addresses
 * @author student
 */
public class ThreadedMain {
    
    public static void main(String[] args) {
        HostBlackListsValidator hblv = new HostBlackListsValidator();
        
        // Test cases as specified in the requirements
        String[] testIPs = {
            "200.24.34.55",   // IP that appears early in blacklists (fast case)
            "202.24.34.55",   // IP that appears dispersed in blacklists
            "212.24.24.55"    // IP that is NOT in any blacklist
        };
        
        int[] threadCounts = {1, 2, 4, 8, 16, 32, 50, 100};
        
        for (String ip : testIPs) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("TESTING IP: " + ip);
            System.out.println("=".repeat(60));
            
            for (int threads : threadCounts) {
                System.out.println("\n--- Testing with " + threads + " thread(s) ---");
                
                long startTime = System.currentTimeMillis();
                List<Integer> blackListOccurrences = hblv.checkHost(ip, threads);
                long endTime = System.currentTimeMillis();
                
                System.out.println("Execution time: " + (endTime - startTime) + " ms");
                System.out.println("Found in " + blackListOccurrences.size() + " blacklists: " + blackListOccurrences);
                
                // Add small delay to see results clearly
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("PERFORMANCE COMPARISON TEST");
        System.out.println("=".repeat(60));
        
        // Performance comparison for IP that requires full search
        String testIP = "202.24.34.55";
        System.out.println("Testing IP: " + testIP + " (dispersed in blacklists)");
        
        // Sequential vs Parallel comparison
        long sequentialTime = measureExecutionTime(hblv, testIP, 1);
        long parallelTime2 = measureExecutionTime(hblv, testIP, 2);
        long parallelTime4 = measureExecutionTime(hblv, testIP, 4);
        long parallelTime8 = measureExecutionTime(hblv, testIP, 8);
        
        System.out.println("\nPerformance Results:");
        System.out.println("Sequential (1 thread): " + sequentialTime + " ms");
        System.out.println("Parallel (2 threads): " + parallelTime2 + " ms - Speedup: " + 
                          String.format("%.2f", (double)sequentialTime / parallelTime2) + "x");
        System.out.println("Parallel (4 threads): " + parallelTime4 + " ms - Speedup: " + 
                          String.format("%.2f", (double)sequentialTime / parallelTime4) + "x");
        System.out.println("Parallel (8 threads): " + parallelTime8 + " ms - Speedup: " + 
                          String.format("%.2f", (double)sequentialTime / parallelTime8) + "x");
    }
    
    private static long measureExecutionTime(HostBlackListsValidator validator, String ip, int threads) {
        // Warm up
        validator.checkHost(ip, threads);
        
        // Actual measurement (average of 3 runs)
        long totalTime = 0;
        int runs = 3;
        
        for (int i = 0; i < runs; i++) {
            long startTime = System.currentTimeMillis();
            validator.checkHost(ip, threads);
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
        }
        
        return totalTime / runs;
    }
}