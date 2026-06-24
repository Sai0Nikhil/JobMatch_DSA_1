import models.*;
import trees.*;
import graphs.*;
import sorting.*;
import algorithms.*;
import java.util.*;
import java.io.*;

// ─────────────────────────────────────────────────────────────────
//  SHARED MODEL CLASSES (package-private – used by all CO files)
// ─────────────────────────────────────────────────────────────────

public class Main {

    // ── Data stores ──────────────────────────────────────────────
    static List<Employer>    employers    = new ArrayList<>();
    static List<Candidate>   candidates   = new ArrayList<>();
    static List<Job>         jobs         = new ArrayList<>();
    static List<Application> applications = new ArrayList<>();
    static List<Skill>       skills       = new ArrayList<>();
    static List<Interview>   interviews   = new ArrayList<>();

    static final String DATA_DIR = "data/";
    static Scanner sc = new Scanner(System.in);

    // ─────────────────────────────────────────────────────────────
    //  MAIN
    // ─────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        printBanner();
        loadAllData();
        buildInterviews(); // generate sample interview slots
        mainMenu();
        saveAllData();
        System.out.println("\n  Data saved. Thank you for using JobMatch!");
    }

    // ─────────────────────────────────────────────────────────────
    //  BANNER
    // ─────────────────────────────────────────────────────────────
    static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║        JOBMATCH – Intelligent Job Recruitment System         ║");
        System.out.println("  ║                  DSA Project – 2025-2026                    ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
        System.out.println("  ║  2500030259 – KONDAVETI GURUCHARAN                          ║");
        System.out.println("  ║  2500030370 – SHAIK MASTAN SAHEB                            ║");
        System.out.println("  ║  2500030215 – NALLURI RUSHMANTH                             ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    // ─────────────────────────────────────────────────────────────
    //  ROLE-BASED MAIN MENU
    // ─────────────────────────────────────────────────────────────
    static void mainMenu() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════╗");
            System.out.println("  ║          MAIN MENU               ║");
            System.out.println("  ╠══════════════════════════════════╣");
            System.out.println("  ║  1.  Employer Portal             ║");
            System.out.println("  ║  2.  Candidate Portal            ║");
            System.out.println("  ║  3.  Admin / Analytics Portal    ║");
            System.out.println("  ║  4.  DSA Modules (All COs)       ║");
            System.out.println("  ║  0.  Exit                        ║");
            System.out.println("  ╚══════════════════════════════════╝");
            System.out.print("  Select role: ");
            int ch = readInt();
            switch (ch) {
                case 1: employerPortal(); break;
                case 2: candidatePortal(); break;
                case 3: adminPortal();    break;
                case 4: dsaModulesMenu(); break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  EMPLOYER PORTAL
    // ─────────────────────────────────────────────────────────────
    static void employerPortal() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════╗");
            System.out.println("  ║            EMPLOYER PORTAL               ║");
            System.out.println("  ╠══════════════════════════════════════════╣");
            System.out.println("  ║  1.  Register Employer                   ║");
            System.out.println("  ║  2.  Post a Job Listing                  ║");
            System.out.println("  ║  3.  View All My Jobs                    ║");
            System.out.println("  ║  4.  View All Employers                  ║");
            System.out.println("  ║  5.  Search Candidate (BST – CO1)        ║");
            System.out.println("  ║  6.  Rank Candidates for a Job (CO5)     ║");
            System.out.println("  ║  7.  Schedule Interviews (Greedy – CO6)  ║");
            System.out.println("  ║  8.  View All Applications               ║");
            System.out.println("  ║  0.  Back                                ║");
            System.out.println("  ╚══════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: registerEmployer();   break;
                case 2: postJob();            break;
                case 3: viewMyJobs();         break;
                case 4: listAllEmployers();   break;
                case 5: TreeStructures.demonstrateBST(sc, candidates); break;
                case 6: rankCandidatesForJob(); break;
                case 7: GreedyDP.demonstrateActivitySelection(sc, interviews); break;
                case 8: listAllApplications(); break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void registerEmployer() {
        System.out.println("\n  -- Register New Employer --");
        String newId = "E" + String.format("%03d", employers.size() + 1);
        System.out.print("  Name: ");          String name = sc.nextLine().trim();
        System.out.print("  Company: ");       String company = sc.nextLine().trim();
        System.out.print("  Email: ");         String email = sc.nextLine().trim();
        System.out.print("  Industry: ");      String industry = sc.nextLine().trim();
        employers.add(new Employer(newId, name, company, email, industry));
        System.out.println("  ✓ Employer registered with ID: " + newId);
    }

    static void postJob() {
        System.out.println("\n  -- Post New Job Listing --");
        System.out.print("  Your Employer ID (e.g. E001): ");
        String empId = sc.nextLine().trim();
        String newId = "J" + String.format("%03d", jobs.size() + 1);
        System.out.print("  Job Title: ");       String title = sc.nextLine().trim();
        System.out.print("  Company Name: ");    String company = sc.nextLine().trim();
        System.out.print("  Required Skills (comma-separated): ");
        String[] reqSkills = sc.nextLine().trim().split(",");
        System.out.print("  Min Salary (Rs): "); int minS = readInt();
        System.out.print("  Max Salary (Rs): "); int maxS = readInt();
        System.out.print("  Location: ");        String loc = sc.nextLine().trim();
        String date = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
        Job j = new Job(newId, empId, title, company, reqSkills, minS, maxS, loc, date);
        jobs.add(j);
        // Also insert into AVL tree
        TreeStructures.jobAVL.insert(minS, title + " @ " + company);
        System.out.println("  ✓ Job posted with ID: " + newId);
    }

    static void viewMyJobs() {
        System.out.print("\n  Enter Employer ID: ");
        String empId = sc.nextLine().trim();
        System.out.println("\n  Jobs posted by " + empId + ":");
        boolean found = false;
        for (Job j : jobs) {
            if (j.employerId.equalsIgnoreCase(empId)) {
                System.out.println("    " + j);
                found = true;
            }
        }
        if (!found) System.out.println("  No jobs found for employer " + empId);
    }

    static void listAllEmployers() {
        System.out.println("\n  All Registered Employers (" + employers.size() + "):");
        for (Employer e : employers) System.out.println("    " + e);
    }

    static void listAllApplications() {
        System.out.println("\n  All Applications (" + applications.size() + "):");
        for (Application a : applications) System.out.println("    " + a);
    }

    static void rankCandidatesForJob() {
        System.out.print("\n  Enter Job ID to rank candidates for: ");
        String jobId = sc.nextLine().trim();
        Job target = null;
        for (Job j : jobs) if (j.id.equalsIgnoreCase(jobId)) { target = j; break; }
        if (target == null) { System.out.println("  Job not found."); return; }

        List<Candidate> ranked = SortingAlgorithms.rankCandidates(
                new ArrayList<>(candidates), target.title, target.requiredSkills);
        System.out.println("\n  Ranked Candidates for: " + target.title);
        System.out.println("  " + "─".repeat(80));
        int rank = 1;
        for (Candidate c : ranked) {
            int score = c.computeMatchScore(target);
            System.out.printf("  #%2d [%d%% match] %s%n", rank++, score, c);
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  CANDIDATE PORTAL
    // ─────────────────────────────────────────────────────────────
    static void candidatePortal() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════╗");
            System.out.println("  ║            CANDIDATE PORTAL              ║");
            System.out.println("  ╠══════════════════════════════════════════╣");
            System.out.println("  ║  1.  Register Profile                    ║");
            System.out.println("  ║  2.  View All Job Listings               ║");
            System.out.println("  ║  3.  Search Jobs by Salary (AVL – CO1)   ║");
            System.out.println("  ║  4.  Apply for a Job                     ║");
            System.out.println("  ║  5.  View My Applications                ║");
            System.out.println("  ║  6.  Skill Match Score (LCS – CO6)       ║");
            System.out.println("  ║  7.  Career Path Finder (Dijkstra – CO4) ║");
            System.out.println("  ║  8.  Fuzzy Skill Search (Edit Dist – CO6)║");
            System.out.println("  ║  9.  Optimize Resume (0/1 Knapsack – CO6)║");
            System.out.println("  ║  0.  Back                                ║");
            System.out.println("  ╚══════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: registerCandidate(); break;
                case 2: listAllJobs();       break;
                case 3: searchJobsBySalary(); break;
                case 4: applyForJob();       break;
                case 5: viewMyApplications(); break;
                case 6: GreedyDP.demonstrateLCS(sc, candidates, jobs); break;
                case 7: ShortestPaths.demonstrateDijkstra(sc); break;
                case 8: GreedyDP.demonstrateEditDistance(sc); break;
                case 9: GreedyDP.demonstrate01Knapsack(sc); break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void registerCandidate() {
        System.out.println("\n  -- Register New Candidate --");
        String newId = "C" + String.format("%03d", candidates.size() + 1);
        System.out.print("  Name: ");     String name = sc.nextLine().trim();
        System.out.print("  Email: ");    String email = sc.nextLine().trim();
        System.out.print("  Skills (comma-separated): ");
        String[] skills = sc.nextLine().trim().split(",");
        System.out.print("  Years of Experience: "); int exp = readInt();
        System.out.print("  Expected Salary (Rs): "); int sal = readInt();
        Candidate c = new Candidate(newId, name, email, skills, exp, sal);
        candidates.add(c);
        // insert into BST
        int numId = Integer.parseInt(newId.substring(1));
        TreeStructures.candidateBST.insert(numId, name + " [" + email + "]");
        System.out.println("  ✓ Registered with ID: " + newId);
    }

    static void listAllJobs() {
        System.out.println("\n  All Job Listings (" + jobs.size() + "):");
        for (Job j : jobs) System.out.println("    " + j);
    }

    static void searchJobsBySalary() {
        System.out.print("\n  Enter minimum salary: "); int lo = readInt();
        System.out.print("  Enter maximum salary: "); int hi = readInt();
        if (TreeStructures.jobAVL.isEmpty()) TreeStructures.loadJobsIntoAVL(jobs);
        List<String> results = TreeStructures.jobAVL.rangeSearch(lo, hi);
        System.out.println("\n  Jobs with salary Rs." + lo + " - Rs." + hi + ":");
        if (results.isEmpty()) System.out.println("  No jobs found in this range.");
        else for (String r : results) System.out.println("    " + r);
    }

    static void applyForJob() {
        System.out.print("\n  Enter your Candidate ID: ");  String cId = sc.nextLine().trim();
        System.out.print("  Enter Job ID to apply for: "); String jId = sc.nextLine().trim();
        Candidate cand = null; Job job = null;
        for (Candidate c : candidates) if (c.id.equalsIgnoreCase(cId)) { cand = c; break; }
        for (Job j : jobs) if (j.id.equalsIgnoreCase(jId)) { job = j; break; }
        if (cand == null) { System.out.println("  Candidate not found."); return; }
        if (job == null)  { System.out.println("  Job not found."); return; }
        int score = cand.computeMatchScore(job);
        applications.add(new Application(cId, jId, "Applied", score));
        System.out.println("  ✓ Applied successfully! Match Score: " + score + "%");
    }

    static void viewMyApplications() {
        System.out.print("\n  Enter your Candidate ID: "); String cId = sc.nextLine().trim();
        boolean found = false;
        System.out.println("\n  Applications for " + cId + ":");
        for (Application a : applications) {
            if (a.candidateId.equalsIgnoreCase(cId)) {
                System.out.println("    " + a);
                found = true;
            }
        }
        if (!found) System.out.println("  No applications found.");
    }

    // ─────────────────────────────────────────────────────────────
    //  ADMIN / ANALYTICS PORTAL
    // ─────────────────────────────────────────────────────────────
    static void adminPortal() {
        while (true) {
            System.out.println("\n  ╔════════════════════════════════════════════╗");
            System.out.println("  ║          ADMIN / ANALYTICS PORTAL          ║");
            System.out.println("  ╠════════════════════════════════════════════╣");
            System.out.println("  ║  1.  Salary Analytics (Segment Tree – CO2) ║");
            System.out.println("  ║  2.  Application Count (Fenwick – CO2)     ║");
            System.out.println("  ║  3.  Skill Network MST (Kruskal/Prim – CO3)║");
            System.out.println("  ║  4.  Topological Skill Order (CO3)         ║");
            System.out.println("  ║  5.  Strongly Connected Skills (SCC – CO3) ║");
            System.out.println("  ║  6.  All-Pairs Career Paths (Floyd – CO4)  ║");
            System.out.println("  ║  7.  Run Sorting Benchmark (CO5)           ║");
            System.out.println("  ║  8.  B-Tree Job Index (CO2)                ║");
            System.out.println("  ║  9.  View Summary Stats                    ║");
            System.out.println("  ║  0.  Back                                  ║");
            System.out.println("  ╚════════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                case 1: MultiWayTrees.demonstrateSegmentTree(sc, jobs);           break;
                case 2: MultiWayTrees.demonstrateFenwickTree(sc, applications);   break;
                case 3: GraphTraversals.demonstrateMST(sc);                       break;
                case 4: GraphTraversals.demonstrateTopologicalSort(sc);           break;
                case 5: GraphTraversals.demonstrateSCC(sc);                       break;
                case 6: ShortestPaths.demonstrateFloydWarshall(sc);              break;
                case 7: SortingAlgorithms.runBenchmark(candidates);              break;
                case 8: MultiWayTrees.demonstrateBTree(sc, jobs);                break;
                case 9: summaryStats();                                            break;
                case 0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    static void summaryStats() {
        System.out.println("\n  ╔══════════════════════════════════╗");
        System.out.println("  ║         SYSTEM SUMMARY           ║");
        System.out.println("  ╠══════════════════════════════════╣");
        System.out.printf ("  ║  Employers   : %-17d║%n", employers.size());
        System.out.printf ("  ║  Candidates  : %-17d║%n", candidates.size());
        System.out.printf ("  ║  Job Listings: %-17d║%n", jobs.size());
        System.out.printf ("  ║  Applications: %-17d║%n", applications.size());
        System.out.printf ("  ║  Skills      : %-17d║%n", skills.size());
        System.out.printf ("  ║  Interviews  : %-17d║%n", interviews.size());
        System.out.println("  ╚══════════════════════════════════╝");

        // Average match score
        if (!applications.isEmpty()) {
            int total = 0;
            for (Application a : applications) total += a.matchScore;
            System.out.printf("  Average Match Score: %.1f%%%n", (double) total / applications.size());
        }
        // Top candidate
        String topStatus = "Hired";
        for (Application a : applications) {
            if (a.status.equalsIgnoreCase(topStatus))
                System.out.println("  Hired Candidates: Candidate " + a.candidateId + " for Job " + a.jobId);
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  DSA MODULES MENU (all 6 COs)
    // ─────────────────────────────────────────────────────────────
    static void dsaModulesMenu() {
        while (true) {
            System.out.println("\n  ╔══════════════════════════════════════════════════════╗");
            System.out.println("  ║              DSA MODULES  (All 6 COs)                ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO1 – BST & AVL Trees                               ║");
            System.out.println("  ║    1.  BST Operations (Candidate Index)              ║");
            System.out.println("  ║    2.  AVL Tree Operations (Job Salary Index)        ║");
            System.out.println("  ║    3.  BST vs AVL Comparison                         ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO2 – Multi-Way Trees & Range Queries               ║");
            System.out.println("  ║    4.  B-Tree Demo                                   ║");
            System.out.println("  ║    5.  B+ Tree Demo                                  ║");
            System.out.println("  ║    6.  Segment Tree (Salary Range Analytics)         ║");
            System.out.println("  ║    7.  Fenwick Tree / BIT (Application Counts)       ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO3 – Graph Traversals & MST                        ║");
            System.out.println("  ║    8.  BFS & DFS on Skill Network                   ║");
            System.out.println("  ║    9.  MST: Kruskal & Prim                           ║");
            System.out.println("  ║   10.  Topological Sort (Skill Prerequisites)        ║");
            System.out.println("  ║   11.  SCC – Kosaraju's Algorithm                   ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO4 – Shortest Path Algorithms                      ║");
            System.out.println("  ║   12.  Dijkstra – Career Path Finder                ║");
            System.out.println("  ║   13.  Bellman-Ford – Negative Weights              ║");
            System.out.println("  ║   14.  Floyd-Warshall – All-Pairs Paths             ║");
            System.out.println("  ║   15.  Algorithm Comparison (Dijkstra/BF/FW)        ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO5 – Sorting Algorithms & Benchmarking             ║");
            System.out.println("  ║   16.  Sorting Demo & Candidate Ranking              ║");
            System.out.println("  ║   17.  Full Sorting Benchmark                        ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║  CO6 – Greedy & Dynamic Programming                  ║");
            System.out.println("  ║   18.  Activity Selection (Interview Scheduling)     ║");
            System.out.println("  ║   19.  Fractional Knapsack (Resume Optimization)     ║");
            System.out.println("  ║   20.  Huffman Coding (Job Description Compression)  ║");
            System.out.println("  ║   21.  Coin Change (Skill Credits)                   ║");
            System.out.println("  ║   22.  0/1 Knapsack (Skill Certifications)           ║");
            System.out.println("  ║   23.  LCS (Skill Matching)                          ║");
            System.out.println("  ║   24.  LIS (Career Progression)                      ║");
            System.out.println("  ║   25.  Edit Distance (Fuzzy Skill Matching)          ║");
            System.out.println("  ║   26.  Matrix Chain Multiplication                   ║");
            System.out.println("  ║   27.  Greedy vs DP Comparison                       ║");
            System.out.println("  ╠══════════════════════════════════════════════════════╣");
            System.out.println("  ║    0.  Back to Main Menu                             ║");
            System.out.println("  ╚══════════════════════════════════════════════════════╝");
            System.out.print("  Choice: ");
            int ch = readInt();
            switch (ch) {
                // CO1
                case  1: TreeStructures.demonstrateBST(sc, candidates); break;
                case  2: TreeStructures.demonstrateAVL(sc, jobs);       break;
                case  3: TreeStructures.showBSTvsAVL();                  break;
                // CO2
                case  4: MultiWayTrees.demonstrateBTree(sc, jobs);                 break;
                case  5: MultiWayTrees.demonstrateBPlusTree(sc, jobs);             break;
                case  6: MultiWayTrees.demonstrateSegmentTree(sc, jobs);           break;
                case  7: MultiWayTrees.demonstrateFenwickTree(sc, applications);   break;
                // CO3
                case  8: GraphTraversals.demonstrateBFSDFS(sc, skills);            break;
                case  9: GraphTraversals.demonstrateMST(sc);                       break;
                case 10: GraphTraversals.demonstrateTopologicalSort(sc);           break;
                case 11: GraphTraversals.demonstrateSCC(sc);                       break;
                // CO4
                case 12: ShortestPaths.demonstrateDijkstra(sc);                    break;
                case 13: ShortestPaths.demonstrateBellmanFord(sc);                 break;
                case 14: ShortestPaths.demonstrateFloydWarshall(sc);               break;
                case 15: ShortestPaths.compareAlgorithms();                        break;
                // CO5
                case 16: SortingAlgorithms.demonstrateSorting(sc, candidates);    break;
                case 17: SortingAlgorithms.runBenchmark(candidates);               break;
                // CO6
                case 18: GreedyDP.demonstrateActivitySelection(sc, interviews);    break;
                case 19: GreedyDP.demonstrateFractionalKnapsack(sc);               break;
                case 20: GreedyDP.demonstrateHuffman(sc);                          break;
                case 21: GreedyDP.demonstrateCoinChange(sc);                       break;
                case 22: GreedyDP.demonstrate01Knapsack(sc);                       break;
                case 23: GreedyDP.demonstrateLCS(sc, candidates, jobs);            break;
                case 24: GreedyDP.demonstrateLIS(sc);                              break;
                case 25: GreedyDP.demonstrateEditDistance(sc);                     break;
                case 26: GreedyDP.demonstrateMatrixChain(sc);                      break;
                case 27: GreedyDP.greedyVsDPComparison();                          break;
                case  0: return;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  DATA LOADING
    // ─────────────────────────────────────────────────────────────
    static void loadAllData() {
        System.out.println("  Loading data...");
        loadEmployers();
        loadCandidates();
        loadJobs();
        loadApplications();
        loadSkills();
        System.out.println("  ✓ All data loaded successfully.");
        System.out.printf("    Employers:%d  Candidates:%d  Jobs:%d  Applications:%d  Skills:%d%n%n",
                employers.size(), candidates.size(), jobs.size(), applications.size(), skills.size());

        // Pre-load trees
        TreeStructures.loadCandidatesIntoBST(candidates);
        TreeStructures.loadJobsIntoAVL(jobs);
    }

    static void loadEmployers() {
        employers.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "employers.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 5) employers.add(new Employer(p[0], p[1], p[2], p[3], p[4]));
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read employers.txt: " + e.getMessage()); }
    }

    static void loadCandidates() {
        candidates.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "candidates.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 6) {
                    String[] skillArr = p[3].split(";");
                    candidates.add(new Candidate(p[0], p[1], p[2], skillArr,
                            Integer.parseInt(p[4].trim()), Integer.parseInt(p[5].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read candidates.txt: " + e.getMessage()); }
    }

    static void loadJobs() {
        jobs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "jobs.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 9) {
                    String[] reqSkills = p[4].split(";");
                    jobs.add(new Job(p[0], p[1], p[2], p[3], reqSkills,
                            Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()), p[7], p[8]));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read jobs.txt: " + e.getMessage()); }
    }

    static void loadApplications() {
        applications.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "applications.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 4) {
                    applications.add(new Application(p[0], p[1], p[2], Integer.parseInt(p[3].trim())));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read applications.txt: " + e.getMessage()); }
    }

    static void loadSkills() {
        skills.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(DATA_DIR + "skills.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length >= 4) {
                    String[] related = p[3].split(";");
                    skills.add(new Skill(p[0], p[1], p[2], related));
                }
            }
        } catch (IOException e) { System.out.println("  [WARN] Cannot read skills.txt: " + e.getMessage()); }
    }

    // ─────────────────────────────────────────────────────────────
    //  DATA SAVING
    // ─────────────────────────────────────────────────────────────
    static void saveAllData() {
        saveEmployers();
        saveCandidates();
        saveJobs();
        saveApplications();
        System.out.println("  ✓ All data saved.");
    }

    static void saveEmployers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "employers.txt"))) {
            for (Employer e : employers)
                pw.println(e.id + "|" + e.name + "|" + e.company + "|" + e.email + "|" + e.industry);
        } catch (IOException e) { System.out.println("  [WARN] Save employers failed."); }
    }

    static void saveCandidates() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "candidates.txt"))) {
            for (Candidate c : candidates)
                pw.println(c.id + "|" + c.name + "|" + c.email + "|" +
                        String.join(";", c.skills) + "|" + c.experience + "|" + c.expectedSalary);
        } catch (IOException e) { System.out.println("  [WARN] Save candidates failed."); }
    }

    static void saveJobs() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "jobs.txt"))) {
            for (Job j : jobs)
                pw.println(j.id + "|" + j.employerId + "|" + j.title + "|" + j.company + "|" +
                        String.join(";", j.requiredSkills) + "|" + j.minSalary + "|" +
                        j.maxSalary + "|" + j.location + "|" + j.postedDate);
        } catch (IOException e) { System.out.println("  [WARN] Save jobs failed."); }
    }

    static void saveApplications() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "applications.txt"))) {
            for (Application a : applications)
                pw.println(a.candidateId + "|" + a.jobId + "|" + a.status + "|" + a.matchScore);
        } catch (IOException e) { System.out.println("  [WARN] Save applications failed."); }
    }

    // ─────────────────────────────────────────────────────────────
    //  BUILD SAMPLE INTERVIEWS (for Greedy Activity Selection)
    // ─────────────────────────────────────────────────────────────
    static void buildInterviews() {
        interviews.clear();
        // 10 sample interview slots (start, end in hours 8..18)
        int[][] slots = { {8,10},{9,11},{10,12},{11,13},{12,14},{13,15},
                          {14,16},{9,14},{11,16},{15,17} };
        String[] cids = {"C001","C002","C003","C004","C005","C006","C007","C008","C009","C010"};
        String[] jids = {"J001","J002","J003","J004","J005","J001","J002","J003","J004","J005"};
        for (int i = 0; i < slots.length; i++) {
            interviews.add(new Interview("I" + String.format("%03d", i + 1),
                    cids[i], jids[i], slots[i][0], slots[i][1]));
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  UTILITY – safe integer read
    // ─────────────────────────────────────────────────────────────
    static int readInt() {
        while (true) {
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("  [!] Please enter a valid number: ");
            }
        }
    }
}
