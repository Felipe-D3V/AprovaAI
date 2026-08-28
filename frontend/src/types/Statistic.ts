export interface Statistic {

    totalAnswered: number;

    correctAnswers: number;

    wrongAnswers: number;

    accuracy: number;

    subjectStatistics: {
        subject: string;
        accuracy: number;
    }[];

}