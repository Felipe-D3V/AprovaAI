export interface StudyPlanTopic {

    id: number;

    topic: string;

    completed: boolean;

}

export interface StudyPlanSubject {

    subject: string;

    progress: number;

    topics: StudyPlanTopic[];

}

export interface StudyPlan {

    id: number;

    subjects: StudyPlanSubject[];

}