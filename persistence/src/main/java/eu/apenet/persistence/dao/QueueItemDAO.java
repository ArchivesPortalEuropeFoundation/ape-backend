package eu.apenet.persistence.dao;

import java.util.List;

import eu.apenet.persistence.vo.QueueItem;

/**
 * 
 * @author Jara
 *
 */

public interface QueueItemDAO extends GenericDAO<QueueItem, Integer> {
	Long countItems();
	List<QueueItem> getItemsWithErrors();
	List<QueueItem> getFirstItems();
	List<QueueItem> getDisabledItems();
	QueueItem getFirstItem();
	QueueItem getFirstItemWithAI();
	boolean hasItemsWithErrors(int aiId);
    Long getPositionOfFirstItem(int aiId);
    Long countItems(int aiId);
    List<Object[]> countByArchivalInstitutions();
    List<QueueItem> getItemsOfInstitution(Integer aiId);
    List<QueueItem> getErrorItemsOfInstitution(Integer aiId);
    void setPriorityToQueueOfArchivalInstitution(Integer aiId, Integer priority);
    /**
     * @return true if a queue item references the given up_file id.
     */
    boolean isUpFileInQueue(Integer upFileId);
}

