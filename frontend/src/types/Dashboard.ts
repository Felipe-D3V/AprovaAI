export interface DashboardSubject {

    subject: string;

    accuracy: number;

}


export interface DashboardProgress {

    totalAnswered: number;

    correctAnswers: number;

    wrongAnswers: number;

    accuracy: number;

    subjectsStudied: number;

}


export interface Dashboard {

    user: {

        avatar: string;

        email: string;

        id: number;

        level: string;

        name: string;

        targetScore: number;

    };

    progress: DashboardProgress;

    studyPlanProgress: number;

    subjects: DashboardSubject[];

}