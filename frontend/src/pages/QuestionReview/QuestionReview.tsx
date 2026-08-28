import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";

import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";

import {
    getQuestionById,
    getQuestionHistory
} from "../../services/questionService";

import type {
    Question,
    QuestionAttempt
} from "../../types/Question";


export default function QuestionReview() {

    const { id } = useParams();

    const navigate = useNavigate();

    const [question, setQuestion] =
        useState<Question | null>(null);

    const [attempt, setAttempt] =
        useState<QuestionAttempt | null>(null);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState("");


    useEffect(() => {

        async function loadReview() {

            try {

                if (!id) {
                    throw new Error(
                        "Questão não encontrada."
                    );
                }

                const questionId =
                    Number(id);

                const [
                    questionResponse,
                    historyResponse
                ] = await Promise.all([
                    getQuestionById(questionId),
                    getQuestionHistory()
                ]);


                const questionAttempt =
                    historyResponse.find(
                        item =>
                            item.questionId === questionId
                    );


                if (!questionAttempt) {

                    throw new Error(
                        "Tentativa não encontrada."
                    );

                }


                setQuestion(
                    questionResponse
                );

                setAttempt(
                    questionAttempt
                );

            } catch (error) {

                console.error(error);

                setError(
                    "Não foi possível carregar a revisão da questão."
                );

            } finally {

                setLoading(false);

            }

        }

        loadReview();

    }, [id]);


    if (loading) {

        return (

            <AuthLayout>

                <div className="max-w-4xl mx-auto">

                    <p className="text-gray-500">
                        Carregando questão...
                    </p>

                </div>

            </AuthLayout>

        );

    }


    if (error || !question || !attempt) {

        return (

            <AuthLayout>

                <div className="
                    max-w-4xl
                    mx-auto
                    text-center
                ">

                    <p className="
                        text-red-500
                        mb-6
                    ">
                        {error}
                    </p>

                    <button
                        onClick={() =>
                            navigate("/history")
                        }
                        className="
                            px-5
                            py-3
                            rounded-xl
                            bg-blue-600
                            text-white
                            font-semibold
                            hover:bg-blue-700
                            transition
                        "
                    >
                        Voltar ao histórico
                    </button>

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

                <button
                    onClick={() =>
                        navigate("/history")
                    }
                    className="
                        mb-6
                        text-sm
                        font-semibold
                        text-blue-600
                        hover:text-blue-700
                    "
                >
                    ← Voltar ao histórico
                </button>


                <div className="
                    bg-white
                    rounded-2xl
                    shadow-md
                    p-8
                    space-y-8
                ">

                    <div>

                        <div className="
                            flex
                            items-center
                            justify-between
                            gap-4
                            mb-4
                        ">

                            <span className="
                                text-blue-600
                                font-semibold
                            ">
                                Questão {question.id}
                            </span>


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

                        </div>


                        <h1 className="
                            text-2xl
                            font-bold
                            text-gray-900
                            mb-6
                        ">
                            {question.title}
                        </h1>


                        {question.context && (

                            <div className="
                                text-gray-700
                                leading-relaxed
                                whitespace-pre-line
                                mb-6
                            ">
                                {question.context}
                            </div>

                        )}


                        {question.alternativesIntroduction && (

                            <p className="
                                font-medium
                                text-gray-800
                                mb-4
                            ">
                                {question.alternativesIntroduction}
                            </p>

                        )}

                    </div>


                    <div className="space-y-3">

                        {question.alternatives.map(
                            (alternative, index) => {

                                const isSelected =
                                    alternative.id ===
                                    attempt.selectedAlternativeId;

                                const isCorrect =
                                    alternative.id ===
                                    question.alternatives
                                        .find(
                                            item =>
                                                item.correct
                                        )?.id;


                                return (

                                    <div
                                        key={
                                            alternative.id
                                        }
                                        className={`
                                            w-full
                                            rounded-xl
                                            p-4
                                            border-2

                                            ${
                                                isCorrect
                                                    ? `
                                                        border-green-500
                                                        bg-green-50
                                                        text-green-800
                                                    `
                                                    : isSelected
                                                        ? `
                                                            border-red-500
                                                            bg-red-50
                                                            text-red-800
                                                        `
                                                        : `
                                                            border-gray-200
                                                            text-gray-700
                                                        `
                                            }
                                        `}
                                    >

                                        <span className="
                                            font-semibold
                                            mr-2
                                        ">
                                            {String.fromCharCode(
                                                65 + index
                                            )}.
                                        </span>

                                        {alternative.text}


                                        <div className="
                                            mt-2
                                            text-sm
                                            font-semibold
                                        ">

                                            {isCorrect && (
                                                <span className="
                                                    text-green-600
                                                ">
                                                    ✓ Resposta correta
                                                </span>
                                            )}


                                            {isSelected &&
                                                !isCorrect && (
                                                    <span className="
                                                        text-red-600
                                                    ">
                                                        ✗ Sua resposta
                                                    </span>
                                                )}

                                        </div>

                                    </div>

                                );

                            }
                        )}

                    </div>


                    <div className="
                        pt-4
                        border-t
                        border-gray-200
                    ">

                        <p className="
                            text-sm
                            text-gray-500
                        ">
                            Respondida em{" "}
                            {new Date(
                                attempt.answeredAt
                            ).toLocaleString("pt-BR")}
                        </p>

                    </div>

                </div>

            </div>

        </AuthLayout>

    );

}