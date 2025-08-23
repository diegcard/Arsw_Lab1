package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 * Simple performance demonstration for Part III
 * @author Diego Cardenas
 */
public class SimplePerformanceTest {
    
    public static void main(String[] args) {
        HostBlackListsValidator validator = new HostBlackListsValidator();
        
        // Get number of available processors
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Available CPU cores: " + cores);
        System.out.println();
        
        // Test configurations
        int[] threadCounts = {1, cores, cores * 2, 50, 100};
        String[] testIPs = {"202.24.34.55", "212.24.24.55"};
        
        for (String ip : testIPs) {
            System.out.println("Testing IP: " + ip);
            System.out.println("Threads\tTime (ms)\tSpeedup");
            System.out.println("-".repeat(40));
            
            long baselineTime = 0;
            
            for (int threads : threadCounts) {
                long startTime = System.currentTimeMillis();
                List<Integer> result = validator.checkHost(ip, threads);
                long endTime = System.currentTimeMillis();
                
                long executionTime = endTime - startTime;
                
                if (threads == 1) {
                    baselineTime = executionTime;
                }
                
                double speedup = baselineTime > 0 ? (double) baselineTime / executionTime : 1.0;
                
                System.out.printf("%d\t%d\t\t%.2fx%n", threads, executionTime, speedup);
                System.out.printf("   Found in %d blacklists%n", result.size());
            }
            System.out.println();
        }
    }
}