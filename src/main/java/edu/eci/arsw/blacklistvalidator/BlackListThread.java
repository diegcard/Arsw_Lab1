package edu.eci.arsw.blacklistvalidator;

import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;
import java.util.LinkedList;
import java.util.List;

/**
 * Thread class that searches for a host IP in a segment of blacklist servers
 * @author Diego Cardenas
 */
public class BlackListThread extends Thread {
    
    private int startIndex;
    private int endIndex;
    private String ipAddress;
    private HostBlacklistsDataSourceFacade skds;
    private List<Integer> blackListOccurrences;
    private int occurrencesCount;
    private int checkedListsCount;
    private boolean foundEnough;
    
    /**
     * Constructor for BlackListThread
     * @param startIndex Starting index of the blacklist servers segment
     * @param endIndex Ending index of the blacklist servers segment
     * @param ipAddress IP address to search for
     * @param skds Data source facade instance
     */
    public BlackListThread(int startIndex, int endIndex, String ipAddress, HostBlacklistsDataSourceFacade skds) {
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.ipAddress = ipAddress;
        this.skds = skds;
        this.blackListOccurrences = new LinkedList<>();
        this.occurrencesCount = 0;
        this.checkedListsCount = 0;
        this.foundEnough = false;
    }
    
    @Override
    public void run() {
        for (int i = startIndex; i <= endIndex && !foundEnough; i++) {
            checkedListsCount++;
            
            if (skds.isInBlackListServer(i, ipAddress)) {
                blackListOccurrences.add(i);
                occurrencesCount++;
            }
        }
    }
    
    /**
     * Gets the number of occurrences found by this thread
     * @return Number of occurrences found
     */
    public int getOccurrencesCount() {
        return occurrencesCount;
    }
    
    /**
     * Gets the list of blacklist servers where the IP was found
     * @return List of server indices where IP was found
     */
    public List<Integer> getBlackListOccurrences() {
        return blackListOccurrences;
    }
    
    /**
     * Gets the number of lists checked by this thread
     * @return Number of lists checked
     */
    public int getCheckedListsCount() {
        return checkedListsCount;
    }
    
    /**
     * Signals this thread to stop searching if enough occurrences have been found
     */
    public void setFoundEnough(boolean foundEnough) {
        this.foundEnough = foundEnough;
    }
}