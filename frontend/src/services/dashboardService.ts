import api from "../api/api";

import type {
    Dashboard
} from "../types/Dashboard";


export const getDashboard = async (): Promise<Dashboard> => {

    const response =
        await api.get<Dashboard>("/dashboard");

    return response.data;

};