export interface Alternative {
    id: number;
    text: string;
    file: string | null;
    correct: boolean;
}

export interface Question {
    id: number;
    title: string;
    context: string | null;
    alternativesIntroduction: string | null;
    subject: string;
    topic: string;
    difficulty: string;
    source: string;
    year: number;
    files: string[];
    alternatives: Alternative[];
}

export interface QuestionPage {
    questions: Question[];
    pageSize: number;
    totalElements: number;
    totalPages: number;
    currentPage: number;
}

export interface AnswerQuestionResponse {
    questionId: number;
    selectedAlternativeId: number;
    correctAlternativeId: number;
    correct: boolean;
}

export interface QuestionAttempt {
    id: number;
    questionId: number;
    selectedAlternativeId: number;
    correct: boolean;
    answeredAt: string;
}