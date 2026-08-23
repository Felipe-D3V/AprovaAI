import api from "../api/api";
import type { StudyPlan } from "../types/StudyPlan";

export const getStudyPlan = async (): Promise<StudyPlan> => {

    const response = await api.get<StudyPlan>("/study-plan");

    return response.data;
};

export const completeTopic = async (
    topicId: number
): Promise<void> => {

    await api.put(
        `/study-plan/topics/${topicId}/complete`
    );

};