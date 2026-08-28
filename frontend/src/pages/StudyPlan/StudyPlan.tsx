import { useEffect, useState } from "react";

import SubjectProgress from "../../components/StudyPlan/SubjectProgress";
import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";

import {
    getStudyPlan,
    completeTopic
} from "../../services/studyPlanService";

import type {
    StudyPlan as StudyPlanType
} from "../../types/StudyPlan";


export default function StudyPlan() {

    const [studyPlan, setStudyPlan] =
        useState<StudyPlanType | null>(null);


    useEffect(() => {

        async function loadStudyPlan() {

            try {

                const data = await getStudyPlan();

                setStudyPlan(data);

            } catch (error) {

                console.error(
                    "Erro ao carregar plano de estudos:",
                    error
                );

            }

        }

        loadStudyPlan();

    }, []);


    async function handleCompleteTopic(topicId: number) {

        try {

            await completeTopic(topicId);

            const data = await getStudyPlan();

            setStudyPlan(data);

        } catch (error) {

            console.error(
                "Erro ao concluir tópico:",
                error
            );

        }

    }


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
                    Minha Trilha de Estudos 📚
                </h1>

                <p className="
                    text-gray-500
                    mb-10
                ">
                    Sua preparação personalizada criada pela IA.
                </p>


                <div className="
                    grid
                    md:grid-cols-2
                    gap-8
                ">

                    {studyPlan?.subjects.map((subject) => (

                        <SubjectProgress
                            key={subject.subject}
                            subject={subject.subject}
                            progress={subject.progress}
                            topics={subject.topics}
                            onCompleteTopic={handleCompleteTopic}
                        />

                    ))}

                </div>

            </div>

        </AuthLayout>

    );
}