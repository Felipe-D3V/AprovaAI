import { useState } from "react";

import Card from "../UI/Card/Card";
import Button from "../UI/Button/Button";

import DeleteAccountModal from "./DeleteAccountModal";

import { exportMyData } from "../../services/userService";


export default function AccountSettings() {

    const [isDeleteOpen, setIsDeleteOpen] =
        useState(false);


    async function handleExportData() {

        try {

            const data =
                await exportMyData();


            const json =
                JSON.stringify(
                    data,
                    null,
                    2
                );


            const blob =
                new Blob(
                    [json],
                    {
                        type: "application/json"
                    }
                );


            const url =
                URL.createObjectURL(blob);


            const link =
                document.createElement("a");


            link.href = url;

            link.download =
                "aprovaai-meus-dados.json";


            link.click();


            URL.revokeObjectURL(url);


        } catch (error) {

            console.error(
                "Erro ao exportar dados:",
                error
            );

        }

    }


    return (

        <>

            <Card title="Conta">

                <div className="space-y-4">

                    <Button
                        variant="secondary"
                        onClick={handleExportData}
                    >
                        Exportar meus dados
                    </Button>


                    <Button
                        variant="secondary"
                        onClick={() =>
                            setIsDeleteOpen(true)
                        }
                    >
                        Excluir Conta
                    </Button>

                </div>

            </Card>


            <DeleteAccountModal
                isOpen={isDeleteOpen}
                close={() =>
                    setIsDeleteOpen(false)
                }
            />

        </>

    );

}