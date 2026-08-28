import StatCard from "../../components/Statistics/StatCard";
import SubjectPerformance from "../../components/Statistics/SubjectPerformance";
import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";
import { useEffect, useState } from "react";
import { getStatistics } from "../../services/statisticsService";
import type { Statistic } from "../../types/Statistic";



export default function Statistics(){

    const [statistics, setStatistics] = useState<Statistic | null>(null);

    useEffect(() => {

    async function loadStatistics() {

        try {

            const data = await getStatistics();

            setStatistics(data);

        } catch (error) {

            console.error(
                "Erro ao carregar estatísticas:",
                error
            );

        }

    }

    loadStatistics();

    }, []);

    return (

        <AuthLayout>


            <div className="
                max-w-7xl
                mx-auto
            ">


                <h1 className="
                    text-4xl
                    font-bold
                    mb-3
                    text-gray-900
                    dark:text-white
                ">
                    Minhas Estatísticas 📊
                </h1>


                <p className="
                    text-gray-500
                    mb-10
                ">
                    Acompanhe sua evolução e descubra onde melhorar.
                </p>




                {/* Resumo */}

                <div className="
                    grid
                    md:grid-cols-3
                    gap-6
                    mb-10
                ">


                    <StatCard
                        title="Questões Resolvidas"
                        value={String(statistics?.totalAnswered ?? 0)}
                        description="Total realizado"
                    />


                    <StatCard
                        title="Taxa de Acerto"
                        value={`${statistics?.accuracy.toFixed(1) ?? "0.0"}%`}
                        description="Taxa geral"
                    />


                    <StatCard
                        title="Sequência"
                        value={String(statistics?.correctAnswers ?? 0)}
                        description="Respostas corretas"
                    />


                </div>





                {/* Matérias */}


                <h2 className="
                    text-2xl
                    font-bold
                    mb-6
                    text-gray-900
                    dark:text-white
                ">
                    Desempenho por matéria
                </h2>



                <div className="
                    grid
                    md:grid-cols-2
                    gap-6
                ">


        {statistics?.subjectStatistics.map((subject, index) => {

        const subjectNames: Record<string, string> = {
        MATEMATICA: "Matemática",
        PORTUGUES: "Português",
        NATUREZA: "Natureza",
        HUMANAS: "Humanas"
        };

        const colors = [
        "bg-red-500",
        "bg-blue-500",
        "bg-green-500",
        "bg-yellow-500"
        ];

        return (
        <SubjectPerformance
            key={subject.subject}
            subject={
                subjectNames[subject.subject]
                ?? subject.subject
            }
            progress={subject.accuracy}
            color={colors[index % colors.length]}
        />
        );

})}


                </div>


            </div>


        </AuthLayout>

    );

}