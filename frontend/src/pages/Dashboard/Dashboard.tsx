import {
    Target,
    TrendingUp,
    Brain
} from "lucide-react";


import {getProgress} from "../../services/progressService";
import { useEffect, useState } from "react";
import WelcomeCard from "../../components/Dashboard/WelcomeCard";
import StatsCard from "../../components/Dashboard/StatsCard";
import SubjectCard from "../../components/Dashboard/SubjectCard";
import StudyProgress from "../../components/Dashboard/StudyProgress";
import { useAuth } from "../../contexts/AuthContext";
import QuickActions from "../../components/Dashboard/QuickActions";
import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";
import type { ProgressResponse } from "../../types/Progress";


import {
    getDashboard
} from "../../services/dashboardService";

import type {
    Dashboard as DashboardType
} from "../../types/Dashboard";


export default function Dashboard(){

    useEffect(() => {

    async function loadProgress() {

        try {

            const data = await getProgress();

            setProgress(data);

        } catch (error) {

            console.error(
                "Erro ao carregar progresso:",
                error
            );

        }

    }

    loadProgress();

}, []);

    const [dashboard, setDashboard] =
    useState<DashboardType | null>(null);

        useEffect(() => {

    async function loadDashboard() {

        try {

            const data = await getDashboard();

            setDashboard(data);

        } catch (error) {

            console.error(
                "Erro ao carregar dashboard:",
                error
            );

        }

    }

    loadDashboard();

}, []);

    const [progress, setProgress] = useState<ProgressResponse | null>(null);
    const { user } = useAuth();

    const levelNames: Record<string, string> = {
    BEGINNER: "Iniciante",
    INTERMEDIATE: "Intermediário",
    ADVANCED: "Avançado"
};

const colors = [
    "bg-red-500",
    "bg-blue-500",
    "bg-green-500",
    "bg-yellow-500"
];

    const currentLevel =
    levelNames[user?.level ?? "BEGINNER"] ?? "Iniciante";
    
    return (

        
<AuthLayout>
        
            
            <div className="
                max-w-7xl
                mx-auto
            ">
                


                <WelcomeCard 
                name={user?.name ?? "Estudante"}
                />

                


                <div className="
                    grid
                    md:grid-cols-3
                    gap-6
                    mb-10
                ">

                    <StatsCard
                        icon={<Target className="text-blue-600"/>}
                        title="Meta ENEM"
                        value={`${user?.targetScore ?? 800}+`}
                    />


                    <StatsCard
                        icon={<TrendingUp className="text-green-600"/>}
                        title="Evolução"
                        value={`${progress?.accuracy?.toFixed(1) ?? 0}%`}
                    />


                    <StatsCard
                        icon={<Brain className="text-purple-600"/>}
                        title="Nível Atual"
                        value={currentLevel}
                    />

                </div>



                <StudyProgress
                 progress={dashboard?.studyPlanProgress ?? 0}
                />



                <div className="
                    grid
                    md:grid-cols-3
                    gap-6
                    mt-10
                ">


                    {dashboard?.subjects.map((subject, index) => (

                <SubjectCard
                    key={subject.subject}
                    name={subject.subject}
                    progress={subject.accuracy}
                    color={colors[index % colors.length]}
                />

                ))}

                    
                </div>
                <QuickActions />


            </div>

        
        </AuthLayout>

    );
}