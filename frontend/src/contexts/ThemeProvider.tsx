import { createContext, useContext, useEffect, useState } from "react";

type Theme = "light" | "dark";

interface ThemeContextType {
    theme: Theme;
    setTheme: (theme: Theme) => void;
}

const ThemeContext =
    createContext<ThemeContextType | undefined>(undefined);

export function ThemeProvider({
    children
}: {
    children: React.ReactNode;
}) {

    const [theme, setTheme] = useState<Theme>(() => {

        const savedTheme =
            localStorage.getItem("theme");

        return savedTheme === "dark"
            ? "dark"
            : "light";
    });


    useEffect(() => {

        const root =
            document.documentElement;

        if (theme === "dark") {
            root.classList.add("dark");
        } else {
            root.classList.remove("dark");
        }

        localStorage.setItem(
            "theme",
            theme
        );

    }, [theme]);


    return (
        <ThemeContext.Provider
            value={{
                theme,
                setTheme
            }}
        >
            {children}
        </ThemeContext.Provider>
    );
}


export function useTheme() {

    const context =
        useContext(ThemeContext);

    if (!context) {
        throw new Error(
            "useTheme deve ser usado dentro de ThemeProvider"
        );
    }

    return context;
}