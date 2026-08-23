export interface SubjectStatistic {
    subject: string;
    totalAnswered: number;
    correctAnswers: number;
    wrongAnswers: number;
    accuracy: number;
}

export interface Statistic {
    totalAnswered: number;
    correctAnswers: number;
    wrongAnswers: number;
    accuracy: number;
    subjectStatistics: SubjectStatistic[];
}