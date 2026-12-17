import { Moon, Sun } from "lucide-react";
import { cloneElement } from "react";
import { useTheme } from "@/providers/ThemeProvider";
import { Button } from "./ui/button";

type ModeToggleProps = React.ComponentProps<"button"> & {
	render?: React.ReactElement<{
		onClick?: React.MouseEventHandler<HTMLElement>;
		children?: React.ReactNode;
		className?: string;
		"aria-label"?: string;
	}>;
};

export function ToggleTheme({
	render,
	onClick,
	className,
	children,
	...props
}: ModeToggleProps) {
	{
		const { theme, setTheme } = useTheme();

		const toggleTheme: React.MouseEventHandler<HTMLButtonElement> = (event) => {
			onClick?.(event as React.MouseEvent<HTMLButtonElement>);
			render?.props.onClick?.(event);

			const isDark =
				theme === "dark" ||
				(theme === "system" &&
					window.matchMedia("(prefers-color-scheme: dark)").matches);
			setTheme(isDark ? "light" : "dark");
		};

		const icons = (
			<>
				<Sun className="h-[1.2rem] w-[1.2rem] rotate-0 scale-100 transition-all dark:-rotate-90 dark:scale-0" />
				<Moon className="absolute h-[1.2rem] w-[1.2rem] rotate-90 scale-0 transition-all dark:rotate-0 dark:scale-100" />
			</>
		);

		if (render) {
			return cloneElement(render, {
				...props,
				onClick: toggleTheme,
				"aria-label": render.props["aria-label"] ?? "Alternar tema",
				className: [render.props.className, className]
					.filter(Boolean)
					.join(" "),
				children: (
					<>
						{icons}
						{render.props.children ?? children}
					</>
				),
			});
		}

		return (
			<Button
				variant="ghost"
				size="icon"
				onClick={toggleTheme}
				aria-label="Alternar tema"
				{...props}
			>
				{icons}
				{children}
			</Button>
		);
	}
}
