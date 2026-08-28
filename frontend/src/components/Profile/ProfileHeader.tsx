import { useState } from "react";

import Card from "../UI/Card/Card";
import Button from "../UI/Button/Button";
import Modal from "../UI/Modal/Modal";

import { User } from "lucide-react";

import type { User as UserType } from "../../types/User";
import type { UpdateUserRequest } from "../../types/UpdateUserRequest";

import { updateProfile } from "../../services/userService";


interface ProfileHeaderProps {

    user: UserType;

    onUpdated: (user: UserType) => void;

}


export default function ProfileHeader({
    user,
    onUpdated
}: ProfileHeaderProps) {

    const [isOpen, setIsOpen] =
        useState(false);

    const [name, setName] =
        useState(user.name);

    const [avatar, setAvatar] =
        useState(user.avatar);

    const [targetScore, setTargetScore] =
        useState(user.targetScore);


    const levelNames: Record<string, string> = {

        BEGINNER: "Iniciante",

        INTERMEDIATE: "Intermediário",

        ADVANCED: "Avançado"

    };


    const currentLevel =
        levelNames[user.level] ?? "Iniciante";


    async function handleUpdate() {

        try {

            const data: UpdateUserRequest = {

                name,
                avatar,
                targetScore

            };


            const updatedUser =
                await updateProfile(data);


            onUpdated(updatedUser);

            setIsOpen(false);

        } catch (error) {

            console.error(
                "Erro ao atualizar perfil:",
                error
            );

        }

    }


    return (

        <>

        

            <Card>

                <div className="flex items-center gap-8">


                    <div
                        className="
                            w-32
                            h-32
                            rounded-full
                            bg-blue-100
                            flex
                            items-center
                            justify-center
                        "
                    >

                        <User
                            size={60}
                            className="text-blue-600"
                        />

                    </div>


                    <div className="flex-1">

                        <h2 className="text-3xl font-bold">

                            {user.name}

                        </h2>


                        <p className="text-gray-500 mt-2">

                            {user.email}

                        </p>


                        <div className="mt-6 space-y-1">

                            <p>

                                🎯 Meta ENEM:

                                <strong>
                                    {" "}
                                    {user.targetScore}+
                                </strong>

                            </p>


                            <p>

                                🧠 Nível:

                                <strong>
                                    {" "}
                                    {currentLevel}
                                </strong>

                            </p>

                        </div>

                    </div>


                    <Button
                        onClick={() =>
                            setIsOpen(true)
                        }
                    >
                        Editar Perfil
                    </Button>


                </div>

            </Card>


            <Modal
                isOpen={isOpen}
                close={() =>
                    setIsOpen(false)
                }
            >

                <h2 className="
                    text-2xl
                    font-bold
                    mb-6
                ">
                    Editar Perfil
                </h2>


                <div className="space-y-4">


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                        ">
                            Nome
                        </label>

                        <input
                            type="text"
                            value={name}
                            onChange={(event) =>
                                setName(event.target.value)
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                            "
                        />

                    </div>


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                        ">
                            Avatar
                        </label>

                        <input
                            type="text"
                            value={avatar}
                            onChange={(event) =>
                                setAvatar(event.target.value)
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                            "
                        />

                    </div>


                    <div>

                        <label className="
                            block
                            text-sm
                            font-medium
                            mb-1
                        ">
                            Meta ENEM
                        </label>

                        <input
                            type="number"
                            value={targetScore}
                            onChange={(event) =>
                                setTargetScore(
                                    Number(event.target.value)
                                )
                            }
                            className="
                                w-full
                                border
                                rounded-lg
                                px-3
                                py-2
                            "
                        />

                    </div>


                    <Button
                        onClick={handleUpdate}
                    >
                        Salvar Alterações
                    </Button>


                </div>

            </Modal>

            

        </>

    );

}