import Card from "../UI/Card/Card";

import {
    useTheme
} from "../../contexts/ThemeProvider";


export default function AppearanceSettings() {

    const {
        theme,
        setTheme
    } = useTheme();


    return (

        <Card title="Aparência">

            <div className="space-y-4">

                <label className="
                    flex
                    items-center
                    gap-3
                    dark:text-white
                ">

                    <input
                        type="radio"
                        name="theme"
                        checked={theme === "light"}
                        onChange={() =>
                            setTheme("light")
                        }
                    />

                    Claro

                </label>


                <label className="
                    flex
                    items-center
                    gap-3
                    dark:text-white
                ">

                    <input
                        type="radio"
                        name="theme"
                        checked={theme === "dark"}
                        onChange={() =>
                            setTheme("dark")
                        }
                    />

                    Escuro

                </label>

            </div>

        </Card>

    );
}