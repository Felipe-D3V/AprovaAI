import Sidebar from "../Sidebar/Sidebar";

interface Props {
    children: React.ReactNode;
}

export default function AuthLayout({
    children
}: Props) {

    return (

        <div className="
            flex
            min-h-screen
            bg-slate-50
            dark:bg-slate-900
        ">

            <Sidebar />

            <main className="
                flex-1
                bg-slate-50
                dark:bg-slate-900
                p-8
            ">

                {children}

            </main>

        </div>

    );

}