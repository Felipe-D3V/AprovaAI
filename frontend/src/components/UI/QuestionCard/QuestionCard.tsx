import { useState } from "react";
import type { Question } from "../../../types/Question";
import ReactMarkdown from "react-markdown";
import remarkMath from "remark-math";
import rehypeKatex from "rehype-katex";
import "katex/dist/katex.min.css";



interface QuestionCardProps {
    number: number;
    question: Question;

    answered?: boolean;
    selectedAlternativeId?: number;
    correctAlternativeId?: number;

    onAnswer: (alternativeId: number) => void;
}


export default function QuestionCard({
    number,
    question,
    answered = false,
    selectedAlternativeId,
    correctAlternativeId,
    onAnswer
}: QuestionCardProps) {


    const [selectedOptionId, setSelectedOptionId] =
        useState<number | undefined>(
            selectedAlternativeId
        );


    function handleSelect(optionId: number) {

        if (answered) {
            return;
        }

        setSelectedOptionId(optionId);
    }
    function isBrokenEnemImage(src?: string) {
    return !src || src.includes("broken-image.svg");
}


    function getOptionStyle(alternativeId: number) {

        if (!answered) {

            if (alternativeId === selectedOptionId) {

                return `
                    border-blue-600
                    bg-blue-50
                    text-blue-700
                    dark:bg-blue-500
                    dark:text-blue-100
                `;

            }

            return `
                border-gray-200
                hover:bg-blue-50
                hover:border-blue-600
            `;
        }


        if (alternativeId === correctAlternativeId) {

            return `
                border-green-500
                bg-green-50
                text-green-700
            `;

        }


        if (alternativeId === selectedAlternativeId) {

            return `
                border-red-500
                bg-red-50
                text-red-700
            `;

        }


        return `
            border-gray-200
            opacity-60
        `;
    }


    return (

        <div className="
            bg-white
            dark:bg-gray-800
            rounded-2xl
            shadow-md
            p-8
            space-y-6
        ">

            <div>

                <span className="
                    text-blue-600
                    font-semibold
                ">
                    Questão {number}
                </span>


                <h2 className="
                    text-xl
                    font-bold
                    mt-2
                    text-gray-900
                    dark:text-white
                ">
                    {question.title}
                </h2>


                {question.context && (

                    <div className="
                        mt-4
                        text-gray-700
                        dark:text-gray-300
                        leading-relaxed
                        whitespace-pre-line
                    ">

                        <ReactMarkdown
                        remarkPlugins={[remarkMath]}
                        rehypePlugins={[rehypeKatex]}
                        
                        >
                        {question.context}
                        </ReactMarkdown>
                    </div>

                )}


                {question.alternativesIntroduction && (

                    <div className="
                        mt-4
                        font-medium
                        text-gray-800
                        dark:text-gray-200
                    ">
                        <ReactMarkdown
                        remarkPlugins={[remarkMath]}
                        rehypePlugins={[rehypeKatex]}
                        components={{
                        img: ({ src, alt }) => {
                    if (isBrokenEnemImage(src)) {
                        return null;
                    }

                    return (
                    <img
                    src={src}
                    alt={alt || "Imagem da questão"}
                    className="max-w-full h-auto mx-auto my-4"
                />
            );
        }
    }}
>
                        {question.alternativesIntroduction}
                        </ReactMarkdown>
                    </div>

                )}

            </div>


            <div className="space-y-3">

                {(question.alternatives ?? []).map(
                    (option, index) => (

                        <button
                            key={option.id}
                            disabled={answered}
                            onClick={() =>
                                handleSelect(option.id)
                            }
                            className={`
                                w-full
                                text-left
                                text-gray-900
                                dark:text-gray-100
                                rounded-xl
                                p-4
                                border
                                transition
                                ${getOptionStyle(option.id)}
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
                                
                            {option.text ? (
                            <ReactMarkdown
                                remarkPlugins={[remarkMath]}
                                rehypePlugins={[rehypeKatex]}
                            >
                        {option.text}
                            </ReactMarkdown>
                            ) : option.file && !isBrokenEnemImage(option.file) ? (
                                <img
                                    src={option.file}
                                    alt={`Alternativa ${String.fromCharCode(65 + index)}`}
                                    className="max-w-full h-auto mx-auto"
                                />
                            ) : (
                        <span className="text-gray-500">
                            Alternativa sem conteúdo
                        </span>
                        )}

                        </button>

                    )
                )}

            </div>


            {!answered && selectedOptionId && (

                <button
                    onClick={() =>
                        onAnswer(selectedOptionId)
                    }
                    className="
                        w-full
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
                    Confirmar resposta
                </button>

            )}


            {answered && (

                <p className={`
                    font-semibold
                    ${
                        selectedAlternativeId ===
                        correctAlternativeId
                            ? "text-green-600"
                            : "text-red-600"
                    }
                `}>

                    {selectedAlternativeId ===
                    correctAlternativeId
                        ? "✓ Resposta correta!"
                        : "✗ Resposta incorreta."
                    }

                </p>

            )}

        </div>

    );
}