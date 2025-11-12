import java.util.*;

public class FIFO {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int frames, pointer = 0, hit = 0, fault = 0, ref_len;
        int[] buffer;
        int[] reference;
        int[][] mem_layout;

        //Take input for number of frames
        System.out.print("Enter number of frames: ");
        frames = sc.nextInt();

        //Take input for length of reference string
        System.out.print("Enter length of reference string: ");
        ref_len = sc.nextInt();

        //Initialize arrays
        reference = new int[ref_len];
        mem_layout = new int[ref_len][frames];
        buffer = new int[frames];

        //Fill buffer with -1 (means empty)
        for (int j = 0; j < frames; j++)
            buffer[j] = -1;

        //Take the reference string
        System.out.println("Enter the reference string values:");
        for (int i = 0; i < ref_len; i++) {
            reference[i] = sc.nextInt();
        }

        // Main FIFO logic
        for (int i = 0; i < ref_len; i++) {
            int search = -1;

            // Check if page is already in memory (hit)
            for (int j = 0; j < frames; j++) {
                if (buffer[j] == reference[i]) {
                    search = j;
                    hit++;
                    break;
                }
            }

            // If not found, replace oldest page (fault)
            if (search == -1) {
                buffer[pointer] = reference[i];
                fault++;
                pointer++;

                // If pointer reaches end, start replacing from beginning
                if (pointer == frames)
                    pointer = 0;
            }

            // Store the memory layout after each reference
            for (int j = 0; j < frames; j++) {
                mem_layout[i][j] = buffer[j];
            }
        }

        //Display the memory layout
        System.out.println("\nMemory Layout:");
        for (int j = 0; j < frames; j++) {
            for (int i = 0; i < ref_len; i++) {
                System.out.printf("%3d ", mem_layout[i][j]);
            }
            System.out.println();
        }

        // Show the results
        System.out.println("\nNumber of Hits: " + hit);
        System.out.println("Number of Faults: " + fault);
        System.out.println("Hit Ratio: " + (float) hit / ref_len);

        sc.close();
    }
}

