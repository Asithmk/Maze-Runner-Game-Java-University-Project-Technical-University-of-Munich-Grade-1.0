package de.tum.cit.fop.network;


/**
 * Experiment to try to guarantee efficient insertion and access
 * Linked list of ScorePages, with initially 10 entries
 * When a new entry is inserted, try to use empty space in the array. Whenever the page is full create a new one with 10 entries
 */
public class ScoreContainer {
    public static final int SIZE = 10;

    int length;

    ScoreEntry[] scores;

    ScoreContainer prev = null;
    ScoreContainer next = null;

    public ScoreContainer(ScoreContainer prev, ScoreEntry[] scores, int length) {
        this.prev = prev;
        this.scores = scores;
        this.length = length;
    }

    /**
     * Fill an array with scores recursively
     * @param start: The idx to start with relative to this container
     * @param remainingCount: The remaining amount of elements which need to be filled
     * @param arr: The array that should be filled
     */
    public void getScorePage(int start,int remainingCount,ScoreEntry[] arr) {
        /**
         * Use scores from this container to fill arr
         */
        if (start<length && start >= 0) {
            int count = Math.min(length - start, remainingCount);
            if (count >= 0) System.arraycopy(scores, start + 0, arr, 0 + arr.length - remainingCount, count);
            start = length;
            remainingCount = remainingCount - count;
        }
        /**
         * Still some more copying needed from next page
         */
        if (remainingCount>0) {
            /**
             * fill with null
             */
            if (next == null ||start <0) {
                for (int i = arr.length-remainingCount; i<arr.length; i++) {
                    arr[i]=null;
                }

            }
            /**
             * use recursion on next container
             */
            else {
                next.getScorePage(start-length,remainingCount,arr);
            }
        }
    }

    public ScoreEntry getFirst() {
        return scores[0];
    }

    public static int findIndexInArr(ScoreEntry entry, ScoreEntry[] arr, int length) {
        int a = 0;
        int b = length;
        while (a<b) {
            int mid = (a+b-1)/2;
            if (arr[mid].compareTo(entry) >= 0) {
                b = mid-1;
            } else {
                a = mid+1;
            }
        }
        boolean before = arr[a] == null || arr[a].compareTo(entry) >= 0;
        return before ? a : a+1;
    }

    public void shiftArray(int start) {
        for (int i = length; i>=start; i--) {
            ScoreEntry before = null;
            if (i>0) before = scores[i-1];
            scores[i] = before;
        }
    }

    public int addEntry(ScoreEntry entry) {
        if (next == null || next.getFirst().compareTo(entry) >= 0) {
            int idx = findIndexInArr(entry,scores,length);
            if (idx<length) shiftArray(idx);
            scores[idx] = entry;
            length++;
            if (length==SIZE*2) {
                ScoreEntry[] newArr = new ScoreEntry[2*SIZE];
                System.arraycopy(scores,SIZE,newArr,0,SIZE);
                ScoreContainer newContainer = new ScoreContainer(this,newArr,SIZE);
                newContainer.setNext(next);
                setNext(newContainer);
            }
            return idx;
        } else {
            return next.addEntry(entry)+length;
        }
    }

    public void setNext(ScoreContainer n) {
        this.next = n;
    }

    public ScoreEntry[] getScores() {
        return scores;
    }
    public int getLength() {
        return length;
    }
    public ScoreContainer getNext() {
        return next;
    }


}
