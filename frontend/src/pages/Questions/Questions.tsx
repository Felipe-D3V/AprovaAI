import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";

import QuestionCard from "../../components/UI/QuestionCard/QuestionCard";
import ProgressBar from "../../components/UI/ProgressBar/ProgressBar";
import AuthLayout from "../../components/Layout/AuthLayout/AuthLayout";
import QuestionListItem from "../../components/UI/QuestionCard/QuestionListItem";

import {
    getQuestions,
    getQuestionById,
    answerQuestion
} from "../../services/questionService";

import type { Question } from "../../types/Question";


export default function Questions() {

    const { id } = useParams();

    const navigate = useNavigate();

    const [questions, setQuestions] =
        useState<Question[]>([]);

    const [loading, setLoading] =
        useState(true);

    const [error, setError] =
        useState("");

       

    // -------------------------
    // Paginação
    // -------------------------

    const [page, setPage] =
        useState(0);

    const [totalPages, setTotalPages] =
        useState(0);

    const [totalElements, setTotalElements] =
        useState(0);


    // -------------------------
    // Modo de visualização
    // -------------------------

    const [showAll, setShowAll] =
        useState(false);


    const pageSize =
        showAll ? 25 : 1;


    // -------------------------
    // Filtros
    // -------------------------

    const [search, setSearch] =
        useState("");

    const [subject, setSubject] =
        useState("");

    const [topic, setTopic] =
        useState("");

    const [difficulty, setDifficulty] =
        useState("");


    const [appliedFilters, setAppliedFilters] = 
    useState({
    search: "",
    subject: "",
    topic: "",
    difficulty: ""
});


    // -------------------------
    // Respostas
    // -------------------------

    const [answers, setAnswers] =
        useState<
            Record<
                number,
                {
                    selectedAlternativeId: number;
                    correctAlternativeId: number;
                }
            >
        >({});


    const answered =
        Object.keys(answers).length;


    // -------------------------
    // Carregar questões
    // -------------------------

useEffect(() => {

    async function loadQuestions() {

        try {

            setLoading(true);
            setError("");

            // -------------------------
            // Resolução de questão específica
            // -------------------------

            if (id) {

                const question =
                    await getQuestionById(
                        Number(id)
                    );

                setQuestions([question]);

                setTotalPages(1);
                setTotalElements(1);

                return;
            }


            // -------------------------
            // Banco de questões normal
            // -------------------------

            const response =
                await getQuestions(
                    page,
                    pageSize,
                    appliedFilters
                );

            setQuestions(
                response.questions
            );

            setTotalPages(
                response.totalPages
            );

            setTotalElements(
                response.totalElements
            );

        } catch (error) {

            console.error(error);

            setError(
                "Não foi possível carregar as questões."
            );

        } finally {

            setLoading(false);

        }

    }

    loadQuestions();

}, [
    id,
    page,
    pageSize,
    appliedFilters
]);


    // -------------------------
    // Filtros
    // -------------------------

    function handleApplyFilters() {

    setAppliedFilters({
        search,
        subject,
        topic,
        difficulty
    });

    setPage(0);
    }


    // -------------------------
    // Alternar modo
    // -------------------------

    function toggleViewMode() {

    if (id) {
        navigate("/questions");
        return;
    }

    setShowAll(
        previous => !previous
    );

    setPage(0);

}

    // -------------------------
    // Responder
    // -------------------------

    async function handleAnswer(
        questionId: number,
        alternativeId: number
    ) {

        if (answers[questionId]) {
            return;
        }

        try {

            const response =
                await answerQuestion(
                    questionId,
                    alternativeId
                );

            setAnswers(previous => ({
                ...previous,

                [questionId]: {

                    selectedAlternativeId:
                        response.selectedAlternativeId,

                    correctAlternativeId:
                        response.correctAlternativeId

                }

            }));

        } catch (error) {

            console.error(
                "Erro ao responder questão:",
                error
            );

        }

    }


    // -------------------------
    // Loading
    // -------------------------

    if (loading) {

        return (

            <AuthLayout>

                <div className="max-w-5xl mx-auto">

                    <p className="text-gray-500">
                        Carregando questões...
                    </p>

                </div>

            </AuthLayout>

        );

    }


    // -------------------------
    // Error
    // -------------------------

    if (error) {

        return (

            <AuthLayout>

                <div className="max-w-5xl mx-auto">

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
                max-w-5xl
                mx-auto
            ">

                {/* Cabeçalho */}

                <div className="
                    flex
                    items-start
                    justify-between
                    gap-4
                    mb-8
                ">

                    <div>

                        <h1 className="
                            text-4xl
                            font-bold
                            mb-3
                            text-gray-900
                            dark:text-white
                        ">
                            Banco de Questões 📝
                        </h1>

                        <p className="
                            text-gray-500
                        ">
                            Pratique e melhore seu desempenho.
                        </p>

                    </div>

                
                    <button
                        onClick={toggleViewMode}
                        className="
                            px-5
                            py-3
                            rounded-xl
                            bg-blue-600
                            text-white
                            font-semibold
                            hover:bg-blue-700
                            transition
                            whitespace-nowrap
                        "
                    >
                    {id
                            ? "Mostrar todas as questões"
                            : showAll
                                ? "Modo foco"
                                : "Mostrar todas as questões"
                    }

                    </button>
                    

                </div>


                {/* Filtros */}
                {showAll && (

                <div className="
                    bg-white
                    dark:bg-gray-800
                    rounded-2xl
                    shadow-md
                    p-6
                    mb-8
                ">

                    <div className="
                        grid
                        grid-cols-1
                        md:grid-cols-2
                        lg:grid-cols-4
                        gap-4
                    ">

                        <input
                            type="text"
                            placeholder="Buscar questão..."
                            value={search}
                            onChange={event =>
                            setSearch(event.target.value)
                        }
                            
                            className="
                                px-4
                                py-3
                                rounded-xl
                                border
                                border-gray-200
                                dark:border-gray-600
                                dark:bg-gray-700
                                dark:text-white
                                outline-none
                                focus:ring-2
                                focus:ring-blue-500
                            "
                        />


                        <select
                         value={subject}
                        onChange={event =>
                            setSubject(event.target.value)
                        }
                        className="
                        px-4
                        py-3
                        rounded-xl
                        border
                        border-gray-200
                        dark:border-gray-600
                        dark:bg-gray-700
                        dark:text-white
                        outline-none
                        focus:ring-2
                        focus:ring-blue-500
                        "
                        >
                        <option value="">
                            Todas as disciplinas
                        </option>

                        <option value="linguagens">
                            Linguagens
                        </option>

                        <option value="matemática">
                            Matemática
                        </option>

                        <option value="ciências Humanas">
                            Ciências Humanas
                        </option>

                        <option value="ciências da Natureza">
                            Ciências da Natureza
                        </option>
                        </select>


                        <select
                            value={difficulty}
                            onChange={event =>
                            setDifficulty(event.target.value)
                            }
                            className="
                                px-4
                                py-3
                                rounded-xl
                                border
                                border-gray-200
                                dark:border-gray-600
                                dark:bg-gray-700
                                dark:text-white
                                outline-none
                                focus:ring-2
                                focus:ring-blue-500
                            "
                        >

                            <option value="">
                                Todas as dificuldades
                            </option>

                            <option value="Fácil">
                                Fácil
                            </option>

                            <option value="Médio">
                                Médio
                            </option>

                            <option value="Difícil">
                                Difícil
                            </option>

                        </select>


                        <input
                        type="text"
                        placeholder="Tópico..."
                        value={topic}
                        onChange={event =>
                        setTopic(event.target.value)
                        }
                        className="
                        px-4
                        py-3
                        rounded-xl
                        border
                        border-gray-200
                        dark:border-gray-600
                        dark:bg-gray-700
                        dark:text-white
                        outline-none
                        focus:ring-2
                        focus:ring-blue-500
                        "
                        />

                    <button
                    onClick={handleApplyFilters}
                    className="
                    md:col-span-2
                    lg:col-span-4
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
                    Filtrar questões
                    </button>

                    </div>

                </div>
                )}


                {/* Informações */}

                <div className="
                    flex
                    justify-between
                    items-center
                    mb-6
                    text-gray-600
                    dark:text-gray-300
                ">

                    <span>
                        {totalElements} questões encontradas
                    </span>

                    {!showAll && questions.length > 0 && (

                        <span>
                            Questão {page + 1} de {totalPages}
                        </span>

                    )}

                </div>


                {/* Progresso */}

                {!showAll && questions.length > 0 && (

                    <div className="mb-8">

                        <div className="
                            flex
                            justify-between
                            mb-2
                            text-gray-900
                            dark:text-white
                        ">

                            <span>
                                Questões respondidas nesta sessão
                            </span>

                            <span>
                                {answered}
                            </span>

                        </div>

                        <ProgressBar
                            progress={
                                questions.length === 0
                                    ? 0
                                    : answers[
                                        questions[0]?.id
                                    ]
                                        ? 100
                                        : 0
                            }
                        />

                    </div>

                )}


                {/* Questões */}

<div className={
    showAll
        ? "space-y-3"
        : "space-y-8"
}>

    {questions.map(
        (question, index) => (

            showAll && !id ? (

                <QuestionListItem
                    key={question.id}
                    question={question}
                    number={
                        page * 25 + index + 1
                    }
                />

            ) : (

                <QuestionCard
                    key={question.id}

                    number={
                        page + 1
                    }

                    question={question}

                    answered={
                        Boolean(
                            answers[
                                question.id
                            ]
                        )
                    }

                    selectedAlternativeId={
                        answers[
                            question.id
                        ]?.selectedAlternativeId
                    }

                    correctAlternativeId={
                        answers[
                            question.id
                        ]?.correctAlternativeId
                    }

                    onAnswer={(alternativeId) =>
                        handleAnswer(
                            question.id,
                            alternativeId
                        )
                    }

                />

            )

        )
    )}

</div>


                {/* Nenhuma questão */}

                {questions.length === 0 && (

                    <div className="
                        bg-white
                        dark:bg-gray-800
                        rounded-2xl
                        shadow-md
                        p-10
                        text-center
                    ">

                        <p className="
                            text-gray-500
                            dark:text-gray-400
                        ">
                            Nenhuma questão encontrada.
                        </p>

                    </div>

                )}


                {/* Paginação */}

                {totalPages > 1 && (

                    <div className="
                        flex
                        items-center
                        justify-center
                        gap-4
                        mt-10
                    ">

                        <button
                            disabled={page === 0}
                            onClick={() =>
                                setPage(
                                    previous =>
                                        previous - 1
                                )
                            }
                            className="
                                px-5
                                py-3
                                rounded-xl
                                border
                                border-gray-200
                                text-gray-500
                                dark:text-gray-400
                                dark:border-gray-600
                                disabled:opacity-40
                                hover:bg-gray-100
                                dark:hover:bg-gray-700
                            "
                        >
                            ← Anterior
                        </button>


                        <span className="
                            font-semibold
                            text-gray-700
                            dark:text-gray-200
                        ">
                            {page + 1} / {totalPages}
                        </span>


                        <button
                            disabled={
                                page >=
                                totalPages - 1
                            }
                            onClick={() =>
                                setPage(
                                    previous =>
                                        previous + 1
                                )
                            }
                            className="
                                px-5
                                py-3
                                rounded-xl
                                border
                                border-gray-200
                                dark:border-gray-600
                                text-gray-500
                                dark:text-gray-400
                                disabled:opacity-40
                                hover:bg-gray-100
                                dark:hover:bg-gray-700
                            "
                        >
                            Próxima →
                        </button>

                    </div>

                )}

            </div>

        </AuthLayout>

    );

}
