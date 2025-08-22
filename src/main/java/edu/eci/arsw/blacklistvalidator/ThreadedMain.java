package edu.eci.arsw.blacklistvalidator;

import java.util.List;

/**
 * Test class for the threaded BlackList validator
 * @author student
 */
public class ThreadedMain {
    
    public static void main(String a[]) {
        HostBlackListsValidator hblv = new HostBlackListsValidator();
        
        // Test with different IPs and thread counts
        testHostWithThreads(hblv, "200.24.34.55", 1);
        testHostWithThreads(hblv, "200.24.34.55", 5);
        testHostWithThreads(hblv, "200.24.34.55", 10);
        
        System.out.println("\n--- Testing dispersed IP ---");
        testHostWithThreads(hblv, "202.24.34.55", 1);
        testHostWithThreads(hblv, "202.24.34.55", 5);
        testHostWithThreads(hblv, "202.24.34.55", 10);
        
        System.out.println("\n--- Testing clean IP ---");
        testHostWithThreads(hblv, "212.24.24.55", 1);
        testHostWithThreads(hblv, "212.24.24.55", 5);
        testHostWithThreads(hblv, "212.24.24.55", 10);
    }
    
    private static void testHostWithThreads(HostBlackListsValidator hblv, String ip, int threadCount) {
        System.out.println("\n=== Testing IP: " + ip + " with " + threadCount + " thread(s) ===");
        
        long startTime = System.currentTimeMillis();
        List<Integer> blackListOccurrences = hblv.checkHost(ip, threadCount);
        long endTime = System.currentTimeMillis();
        
        System.out.println("The host was found in the following blacklists: " + blackListOccurrences);
        System.out.println("Total occurrences: " + blackListOccurrences.size());
        System.out.println("Execution time: " + (endTime - startTime) + " ms");
    }
}