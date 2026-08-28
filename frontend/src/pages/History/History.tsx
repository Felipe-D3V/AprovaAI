import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";

import {
    getQuestionHistory
} from "../../services/questionService";

import type {
    QuestionAttempt
} from "../../types/Question";


export default function History() {

    const navigate = useNavigate();

    const [history, setHistory] =
        useState<QuestionAttempt[]>([]);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState("");


    useEffect(() => {

        async function loadHistory() {

            try {

                const response =
                    await getQuestionHistory();

                setHistory(response);

            } catch (error) {

                console.error(error);

                setError(
                    "Não foi possível carregar o histórico."
                );

            } finally {

                setLoading(false);

            }

        }

        loadHistory();

    }, []);


    const correctAnswers =
        history.filter(
            attempt => attempt.correct
        ).length;

    const wrongAnswers =
        history.length - correctAnswers;

    const accuracy =
        history.length === 0
            ? 0
            : Math.round(
                (correctAnswers / history.length) * 100
            );


    if (loading) {

        return (

            <AuthLayout>

                <div className="max-w-4xl mx-auto">

                    <p className="text-gray-500">
                        Carregando histórico...
                    </p>

                </div>

            </AuthLayout>

        );

    }


    if (error) {

        return (

            <AuthLayout>

                <div className="max-w-4xl mx-auto">

                    <p className="text-red-500">
                        {error}
                    </p>

                </div>

            </AuthLayout>

        );

    }


    return (

        <AuthLayout>

            <div className="
                max-w-4xl
                mx-auto
            ">

                <h1 className="
                    text-4xl
                    font-bold
                    mb-3
                    text-gray-900
                    dark:text-white
                ">
                    Histórico de Questões 📚
                </h1>


                <p className="
                    text-gray-500
                    mb-8
                ">
                    Confira suas questões respondidas e seu desempenho.
                </p>


                {history.length > 0 && (

                    <div className="
                        grid
                        grid-cols-1
                        md:grid-cols-3
                        gap-4
                        mb-8
                    ">

                        <div className="
                            bg-white
                            rounded-2xl
                            shadow-md
                            p-5
                        ">

                            <p className="
                                text-sm
                                text-gray-500
                                mb-1
                            ">
                                Respondidas
                            </p>

                            <p className="
                                text-3xl
                                font-bold
                                text-gray-900
                            ">
                                {history.length}
                            </p>

                        </div>


                        <div className="
                            bg-green-50
                            rounded-2xl
                            shadow-md
                            p-5
                        ">

                            <p className="
                                text-sm
                                text-green-600
                                mb-1
                            ">
                                Acertos
                            </p>

                            <p className="
                                text-3xl
                                font-bold
                                text-green-700
                            ">
                                {correctAnswers}
                            </p>

                        </div>


                        <div className="
                            bg-blue-50
                            rounded-2xl
                            shadow-md
                            p-5
                        ">

                            <p className="
                                text-sm
                                text-blue-600
                                mb-1
                            ">
                                Aproveitamento
                            </p>

                            <p className="
                                text-3xl
                                font-bold
                                text-blue-700
                            ">
                                {accuracy}%
                            </p>

                        </div>

                    </div>

                )}


                {history.length === 0 ? (

                    <div className="
                        bg-white
                        rounded-2xl
                        shadow-md
                        p-10
                        text-center
                    ">

                        <p className="
                            text-gray-500
                            mb-2
                        ">
                            Você ainda não respondeu nenhuma questão.
                        </p>

                        <p className="
                            text-sm
                            text-gray-400
                        ">
                            Responda algumas questões para começar
                            a acompanhar seu desempenho.
                        </p>

                    </div>

                ) : (

                    <div className="space-y-4">

                        {history.map((attempt) => (

                            <div
                                key={attempt.id}
                                className="
                                    bg-white
                                    rounded-2xl
                                    shadow-md
                                    p-6
                                    flex
                                    items-center
                                    justify-between
                                    gap-6
                                    transition
                                    hover:shadow-lg
                                "
                            >

                                <div className="min-w-0">

                                    <p className="
                                        font-semibold
                                        text-lg
                                        text-gray-900
                                    ">
                                        Questão {attempt.questionId}
                                    </p>


                                    <p className="
                                        text-sm
                                        text-gray-500
                                        mt-1
                                    ">
                                        Respondida em{" "}
                                        {new Date(
                                            attempt.answeredAt
                                        ).toLocaleString("pt-BR")}
                                    </p>


                                    <p className="
                                        text-sm
                                        text-gray-400
                                        mt-2
                                    ">
                                        Tentativa #{attempt.id}
                                    </p>

                                </div>


                                <div className="
                                    flex
                                    items-center
                                    gap-3
                                    shrink-0
                                ">

                                    <span
                                        className={`
                                            px-4
                                            py-2
                                            rounded-full
                                            text-sm
                                            font-semibold

                                            ${
                                                attempt.correct
                                                    ? `
                                                        bg-green-100
                                                        text-green-700
                                                    `
                                                    : `
                                                        bg-red-100
                                                        text-red-700
                                                    `
                                            }
                                        `}
                                    >

                                        {attempt.correct
                                            ? "✓ Correta"
                                            : "✗ Incorreta"
                                        }

                                    </span>


                                    <button
                                        onClick={() =>
                                            navigate(
                                                `/questions/${attempt.questionId}`
                                            )
                                        }
                                        className="
                                            px-4
                                            py-2
                                            rounded-xl
                                            border
                                            border-gray-200
                                            text-sm
                                            font-semibold
                                            text-gray-700
                                            hover:bg-gray-50
                                            transition
                                        "
                                    >
                                        Revisar →
                                    </button>

                                </div>

                            </div>

                        ))}

                    </div>

                )}

            </div>

        </AuthLayout>

    );

}