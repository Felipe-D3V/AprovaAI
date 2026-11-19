type ButtonProps = {
  children: React.ReactNode;
  variant?: "primary" | "secondary";
  type?: "button" | "submit" | "reset";
  onClick?: () => void;
  disabled?: boolean;
};

export default function Button({
  children,
  variant = "primary",
  type = "button",
  onClick,
  disabled = false,
}: ButtonProps) {
  const base =
    "px-6 py-3 rounded-xl font-semibold transition duration-200";

  const styles = {
    primary:
      "bg-blue-600 text-white hover:bg-blue-700",
    secondary:
      "border border-gray-300 hover:bg-gray-100",
  };

  return (
    <button
      type={type}
      onClick={() => {
      console.log("BOTÃO CLICADO");
      onClick?.();
}}
      disabled={disabled}
      className={`
        ${base}
        ${styles[variant]}
        disabled:opacity-50
        disabled:cursor-not-allowed
      `}
    >
      {children}
    </button>
  );
}