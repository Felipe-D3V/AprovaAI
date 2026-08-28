import { useEffect, useState } from "react";

import Card from "../UI/Card/Card";


interface NotificationPreferences {
    studyReminders: boolean;
    newFeatures: boolean;
    promotionalEmails: boolean;
}


export default function NotificationSettings() {

    const [preferences, setPreferences] =
        useState<NotificationPreferences>(() => {

            const saved =
                localStorage.getItem(
                    "notificationPreferences"
                );

            if (saved) {
                return JSON.parse(saved);
            }

            return {
                studyReminders: true,
                newFeatures: true,
                promotionalEmails: false
            };

        });


    useEffect(() => {

        localStorage.setItem(
            "notificationPreferences",
            JSON.stringify(preferences)
        );

    }, [preferences]);


    function updatePreference(
        key: keyof NotificationPreferences
    ) {

        setPreferences(previous => ({
            ...previous,
            [key]: !previous[key]
        }));

    }


    return (

        <Card title="Notificações">

            <div className="space-y-4">

                <label className="
                    flex
                    items-center
                    gap-3
                    cursor-pointer
                    dark:text-gray-200
                ">

                    <input
                        type="checkbox"
                        checked={
                            preferences.studyReminders
                        }
                        onChange={() =>
                            updatePreference(
                                "studyReminders"
                            )
                        }
                    />

                    Receber lembretes de estudo

                </label>


                <label className="
                    flex
                    items-center
                    gap-3
                    cursor-pointer
                    dark:text-gray-200
                ">

                    <input
                        type="checkbox"
                        checked={
                            preferences.newFeatures
                        }
                        onChange={() =>
                            updatePreference(
                                "newFeatures"
                            )
                        }
                    />

                    Receber novidades

                </label>


                <label className="
                    flex
                    items-center
                    gap-3
                    cursor-pointer
                    dark:text-gray-200
                ">

                    <input
                        type="checkbox"
                        checked={
                            preferences.promotionalEmails
                        }
                        onChange={() =>
                            updatePreference(
                                "promotionalEmails"
                            )
                        }
                    />

                    Emails promocionais

                </label>

            </div>

        </Card>

    );

}