/**
 * In-memory Mock Database — ui-spec §4.1, §6.5
 * Seeds realistic data for Teacher and Students.
 * Resets on page reload, or via resetDb() in /demo-states.
 */

function createInitialState() {
  return {
    users: [
      {
        username: 'teacher_demo',
        password: 'Teacher123@',
        displayName: 'Dr. Alexander Smith',
        role: 'TEACHER',
      },
      {
        username: 'student1_demo',
        password: 'Student123@',
        displayName: 'Emma Watson',
        role: 'STUDENT',
      },
      {
        username: 'student2_demo',
        password: 'Student123@',
        displayName: 'Liam Johnson',
        role: 'STUDENT',
      },
      {
        username: 'student3_demo',
        password: 'Student123@',
        displayName: 'Sophia Davis',
        role: 'STUDENT',
      },
      {
        username: 'teacher_empty',
        password: 'Teacher123@',
        displayName: 'Professor Blank',
        role: 'TEACHER',
      },
      {
        username: 'student_empty',
        password: 'Student123@',
        displayName: 'Oliver Empty',
        role: 'STUDENT',
      },
    ],

    classes: [
      {
        id: 'cls-a',
        name: 'Introduction to Computer Science',
        description: 'Foundational concepts of algorithms, data structures, and computer architecture.',
        code: 'CS101A',
        teacherId: 'teacher_demo',
        createdAt: '2026-10-15T08:00:00.000Z',
        members: [
          { username: 'student1_demo', displayName: 'Emma Watson', joinedAt: '2026-10-16T09:00:00.000Z' },
          { username: 'student2_demo', displayName: 'Liam Johnson', joinedAt: '2026-10-16T10:00:00.000Z' },
          { username: 'student3_demo', displayName: 'Sophia Davis', joinedAt: '2026-10-17T11:00:00.000Z' },
        ],
      },
      {
        id: 'cls-b',
        name: 'Advanced Topics in AI',
        description: 'Seminar course on deep learning architectures.',
        code: 'AI900B',
        teacherId: 'teacher_demo',
        createdAt: '2026-11-01T08:00:00.000Z',
        members: [],
      },
      {
        id: 'cls-c',
        name: 'Empty Sandbox Class',
        description: 'A sandbox classroom with zero materials, quizzes, or assignments.',
        code: 'EMPTY1',
        teacherId: 'teacher_demo',
        createdAt: '2026-11-15T08:00:00.000Z',
        members: [
          { username: 'student1_demo', displayName: 'Emma Watson', joinedAt: '2026-11-15T09:00:00.000Z' },
        ],
      },
    ],

    documents: [
      {
        id: 'doc-1',
        classId: 'cls-a',
        title: 'Syllabus - Fall 2026',
        description: 'Course outline, schedule, grading policies, and office hours.',
        originalFilename: 'Syllabus_Fall2026.pdf',
        fileType: 'pdf',
        fileSizeBytes: 1258291, // 1.2 MB
        uploadedAt: '2026-10-16T09:30:00.000Z',
      },
      {
        id: 'doc-2',
        classId: 'cls-a',
        title: 'Lecture 1 Notes - Intro to Algorithms',
        description: 'Overview of Big-O notation, time and space complexity.',
        originalFilename: 'Lecture1_Notes.docx',
        fileType: 'docx',
        fileSizeBytes: 460800, // 450 KB
        uploadedAt: '2026-10-18T14:00:00.000Z',
      },
      {
        id: 'doc-3',
        classId: 'cls-a',
        title: 'Recommended Reading List',
        description: 'Selected textbooks, research papers, and online tutorials.',
        originalFilename: 'ReadingList.txt',
        fileType: 'txt',
        fileSizeBytes: 15360, // 15 KB
        uploadedAt: '2026-10-19T10:00:00.000Z',
      },
    ],

    quizzes: [
      {
        id: 'qz-1',
        classId: 'cls-a',
        title: 'Algorithms Basics',
        description: 'Check your understanding of asymptotic notations and basic sorting.',
        status: 'PUBLISHED',
        publishedAt: '2026-10-25T10:00:00.000Z',
        deadline: '2026-11-01T23:59:00.000Z', // Past deadline
        timeLimit: 30,
        shuffleQuestions: true,
        shuffleOptions: true,
        questions: [
          {
            id: 'q1',
            text: 'What is the worst-case time complexity of Merge Sort?',
            options: ['O(n^2)', 'O(n log n)', 'O(log n)', 'O(n)'],
            correctIndex: 1,
          },
          {
            id: 'q2',
            text: 'Which data structure follows the First-In First-Out (FIFO) principle?',
            options: ['Stack', 'Binary Tree', 'Queue', 'Heap'],
            correctIndex: 2,
          },
        ],
      },
      {
        id: 'qz-2',
        classId: 'cls-a',
        title: 'Data Structures Sprint',
        description: 'Quick assessment on dynamic arrays and linked lists.',
        status: 'PUBLISHED',
        publishedAt: '2026-11-05T09:00:00.000Z',
        deadline: '2026-12-01T23:59:00.000Z', // Future deadline
        timeLimit: 20,
        shuffleQuestions: false,
        shuffleOptions: false,
        questions: [
          {
            id: 'q1',
            text: 'What is the average time complexity for accessing an element in an array by index?',
            options: ['O(1)', 'O(n)', 'O(log n)', 'O(n log n)'],
            correctIndex: 0,
          },
          {
            id: 'q2',
            text: 'In a singly linked list, which operation requires traversing the entire list?',
            options: ['Insertion at head', 'Deletion of head', 'Accessing the last node', 'Checking if list is empty'],
            correctIndex: 2,
          },
        ],
      },
      {
        id: 'qz-3',
        classId: 'cls-a',
        title: 'Object-Oriented Design',
        description: 'Encapsulation, inheritance, and polymorphism patterns.',
        status: 'PUBLISHED',
        publishedAt: '2026-11-10T14:00:00.000Z',
        deadline: '2026-12-15T23:59:00.000Z', // Future deadline
        timeLimit: 45,
        shuffleQuestions: true,
        shuffleOptions: false,
        questions: [
          {
            id: 'q1',
            text: 'Which OOP principle hides internal representation details of an object?',
            options: ['Inheritance', 'Encapsulation', 'Polymorphism', 'Abstraction'],
            correctIndex: 1,
          },
          {
            id: 'q2',
            text: 'What is method overriding?',
            options: [
              'Writing multiple methods with the same name but different signatures',
              'Redefining a superclass method in a subclass',
              'Declaring a private static method',
              'Deleting a method from parent class',
            ],
            correctIndex: 1,
          },
        ],
      },
      {
        id: 'qz-4',
        classId: 'cls-a',
        title: 'Final Exam Prep',
        description: 'Comprehensive review draft covering all topics.',
        status: 'DRAFT',
        publishedAt: null,
        deadline: '2026-12-20T23:59:00.000Z',
        timeLimit: 60,
        shuffleQuestions: false,
        shuffleOptions: false,
        questions: [
          {
            id: 'q1',
            text: 'Which algorithm is best suited to find the shortest path in an unweighted graph?',
            options: ['Breadth-First Search (BFS)', 'Depth-First Search (DFS)', 'Dijkstra', 'Kruskal'],
            correctIndex: 0,
          },
        ],
      },
      {
        id: 'qz-5',
        classId: 'cls-a',
        title: 'Quick Check: Variables & Types',
        description: 'A 1-minute quick test to verify timer countdown, autosave, and auto-submission.',
        status: 'PUBLISHED',
        publishedAt: '2026-11-14T08:30:00.000Z',
        deadline: '2026-12-31T23:59:00.000Z',
        timeLimit: 1, // 1 minute for fast testing
        shuffleQuestions: false,
        shuffleOptions: false,
        questions: [
          {
            id: 'q1',
            text: 'Is JavaScript statically typed or dynamically typed?',
            options: ['Dynamically typed', 'Statically typed', 'Strongly typed only', 'Untyped'],
            correctIndex: 0,
          },
          {
            id: 'q2',
            text: 'Which keyword declares a block-scoped constant in modern JavaScript?',
            options: ['var', 'const', 'let', 'def'],
            correctIndex: 1,
          },
        ],
      },
    ],

    quizAttempts: [
      // qz-1: all 3 submitted (past deadline)
      {
        id: 'att-1-1',
        quizId: 'qz-1',
        username: 'student1_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-01T14:30:00.000Z',
        submittedAt: '2026-11-01T14:50:00.000Z',
        score: 10.0,
        correctCount: 2,
        totalQuestions: 2,
        answers: { q1: 1, q2: 2 },
      },
      {
        id: 'att-1-2',
        quizId: 'qz-1',
        username: 'student2_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-01T15:00:00.000Z',
        submittedAt: '2026-11-01T15:25:00.000Z',
        score: 5.0,
        correctCount: 1,
        totalQuestions: 2,
        answers: { q1: 1, q2: 0 },
      },
      {
        id: 'att-1-3',
        quizId: 'qz-1',
        username: 'student3_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-01T16:00:00.000Z',
        submittedAt: '2026-11-01T16:15:00.000Z',
        score: 10.0,
        correctCount: 2,
        totalQuestions: 2,
        answers: { q1: 1, q2: 2 },
      },

      // qz-2: student1 submitted, student2 in progress (has attempt -> locks quiz edit!)
      {
        id: 'att-2-1',
        quizId: 'qz-2',
        username: 'student1_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-10T11:00:00.000Z',
        submittedAt: '2026-11-10T11:15:00.000Z',
        score: 10.0,
        correctCount: 2,
        totalQuestions: 2,
        answers: { q1: 0, q2: 2 },
      },
      {
        id: 'att-2-2',
        quizId: 'qz-2',
        username: 'student2_demo',
        status: 'IN_PROGRESS',
        startedAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
        submittedAt: null,
        score: null,
        correctCount: 0,
        totalQuestions: 2,
        answers: { q1: 0 },
      },
      // qz-3: student1 medium score (5.0), student2 low score (2.5) for FE-PL-07 testing
      {
        id: 'att-3-1',
        quizId: 'qz-3',
        username: 'student1_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-12T09:00:00.000Z',
        submittedAt: '2026-11-12T09:20:00.000Z',
        score: 5.0,
        correctCount: 1,
        totalQuestions: 2,
        answers: { q1: 1, q2: 0 },
      },
      {
        id: 'att-3-2',
        quizId: 'qz-3',
        username: 'student2_demo',
        status: 'SUBMITTED',
        startedAt: '2026-11-12T10:00:00.000Z',
        submittedAt: '2026-11-12T10:20:00.000Z',
        score: 2.5,
        correctCount: 0,
        totalQuestions: 2,
        answers: { q1: 0, q2: 0 },
      },
      // qz-4: 0 attempts (draft)
      // qz-5: 0 attempts
    ],

    assignments: [
      {
        id: 'as-1',
        classId: 'cls-a',
        title: 'Programming Assignment 1: Syntax & Loops',
        instructions: 'Implement iterative Fibonacci and Prime checker in your favorite language. Submit your report as PDF or DOCX.',
        status: 'PUBLISHED',
        publishedAt: '2026-10-28T09:00:00.000Z',
        deadline: '2026-11-05T23:59:00.000Z', // Past deadline
        attachmentFilename: 'Assignment1_Starter.pdf',
        attachmentType: 'pdf',
        attachmentSizeBytes: 256000,
      },
      {
        id: 'as-2',
        classId: 'cls-a',
        title: 'Programming Assignment 2: Arrays & Functions',
        instructions: 'Build an in-memory student record manager using arrays and functions. Include unit tests.',
        status: 'PUBLISHED',
        publishedAt: '2026-11-08T11:00:00.000Z',
        deadline: '2026-12-10T23:59:00.000Z', // Future deadline
        attachmentFilename: 'Assignment2_Spec.pdf',
        attachmentType: 'pdf',
        attachmentSizeBytes: 320000,
      },
      {
        id: 'as-3',
        classId: 'cls-a',
        title: 'Bonus Project: Mini CLI',
        instructions: 'Optional command-line calculator for extra credit.',
        status: 'DRAFT',
        publishedAt: null,
        deadline: '2026-12-25T23:59:00.000Z',
        attachmentFilename: null,
        attachmentType: null,
        attachmentSizeBytes: null,
      },
    ],

    assignmentSubmissions: [
      // as-1: student1 Graded, student2 Submitted, student3 Missing (never submitted)
      {
        id: 'sub-1-1',
        assignmentId: 'as-1',
        username: 'student1_demo',
        filename: 'Fibonacci_Emma.pdf',
        fileType: 'pdf',
        fileSizeBytes: 153600,
        submittedAt: '2026-11-04T14:00:00.000Z',
        grade: 9.5,
        feedback: 'Excellent explanation and test cases. Clear code structure and clean submission.',
        gradedAt: '2026-11-06T10:00:00.000Z',
      },
      {
        id: 'sub-1-2',
        assignmentId: 'as-1',
        username: 'student2_demo',
        filename: 'Loops_Liam.docx',
        fileType: 'docx',
        fileSizeBytes: 215040,
        submittedAt: '2026-11-05T20:00:00.000Z',
        grade: null,
        feedback: null,
        gradedAt: null,
      },
      // student3_demo has NO submission for as-1 -> status MISSING

      // as-2: student1 submitted, others not submitted
      {
        id: 'sub-2-1',
        assignmentId: 'as-2',
        username: 'student1_demo',
        filename: 'StudentRecord_Emma.pdf',
        fileType: 'pdf',
        fileSizeBytes: 184320,
        submittedAt: '2026-11-12T10:00:00.000Z',
        grade: null,
        feedback: null,
        gradedAt: null,
      },
    ],
  }
}

// In-memory mutable state
let db = createInitialState()

export const mockDb = {
  get: () => db,
  reset: () => {
    db = createInitialState()
  },
}

