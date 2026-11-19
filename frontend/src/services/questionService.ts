import api from "../api/api";

import type {
    Question,
    QuestionPage,
    AnswerQuestionResponse,
    QuestionAttempt
} from "../types/Question";


export interface QuestionFilters {
    subject?: string;
    topic?: string;
    difficulty?: string;
    search?: string;
}

export const getDiagnosticQuestions = async (): Promise<Question[]> => {

    const response = await api.get<Question[]>(
        "/questions/diagnostic"
    );

    return response.data;
};


export const getQuestions = async (
    page: number = 0,
    size: number = 1,
    filters?: QuestionFilters
): Promise<QuestionPage> => {

    const response =
        await api.get<QuestionPage>("/questions", {
            params: {
                page,
                size,

                ...(filters?.subject && {
                    subject: filters.subject
                }),

                ...(filters?.topic && {
                    topic: filters.topic
                }),

                ...(filters?.difficulty && {
                    difficulty: filters.difficulty
                }),

                ...(filters?.search && {
                    search: filters.search
                })
            }
        });

    return response.data;
};


export const answerQuestion = async (
    questionId: number,
    alternativeId: number
): Promise<AnswerQuestionResponse> => {

    const response =
        await api.post<AnswerQuestionResponse>(
            `/questions/${questionId}/answer`,
            {
                alternativeId
            }
        );

    return response.data;
};


export const getQuestionHistory =
    async (): Promise<QuestionAttempt[]> => {

        const response =
            await api.get<QuestionAttempt[]>(
                "/questions/history"
            );

        return response.data;
    };


export const getQuestionById = async (
    questionId: number
): Promise<Question> => {

    const response =
        await api.get<Question>(
            `/questions/${questionId}`
        );

    return response.data;
};

export const completeDiagnostic = async (
    questionIds: number[]
): Promise<void> => {

    await api.post("/questions/diagnostic/complete", {
        questionIds
    });

};