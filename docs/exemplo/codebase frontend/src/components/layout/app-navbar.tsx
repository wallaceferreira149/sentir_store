import { Separator } from "@base-ui/react/separator";
import { Moon, Sun } from "lucide-react";
import { useTheme } from "@/providers/theme-provider";
import {
	Breadcrumb,
	BreadcrumbItem,
	BreadcrumbLink,
	BreadcrumbList,
	BreadcrumbSeparator,
} from "../ui/breadcrumb";
import { Button } from "../ui/button";
import { SidebarTrigger } from "../ui/sidebar";
import { Tooltip, TooltipContent, TooltipTrigger } from "../ui/tooltip";

export function AppNavBar() {
	const { theme, setTheme } = useTheme();
	return (
		<header className="flex h-16 shrink-0 items-center gap-2 transition-[width,height] ease-linear">
			<div className="flex items-center gap-2 px-4">
				<SidebarTrigger className="-ml-1" />
				<Separator
					orientation="vertical"
					className="mr-2 data-[orientation=vertical]:h-4"
				/>
				<Breadcrumb>
					<BreadcrumbList>
						<BreadcrumbItem className="hidden md:block">
							<BreadcrumbLink href="#">Operacional</BreadcrumbLink>
						</BreadcrumbItem>
						<BreadcrumbSeparator />
						<BreadcrumbItem className="hidden md:block">
							<BreadcrumbLink href="#">Manutenção operacional</BreadcrumbLink>
						</BreadcrumbItem>
					</BreadcrumbList>
				</Breadcrumb>
			</div>
			<div className="ml-auto">
				<Tooltip>
					<TooltipTrigger>
						<Button
							variant="ghost"
							size="icon-lg"
							onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
							aria-label="Mudar tema"
							className="mr-2"
						>
							<Sun className="h-5 w-5 rotate-0 scale-100 transition-all dark:-rotate-90 dark:scale-0" />
							<Moon className="absolute h-5 w-5 rotate-90 scale-0 transition-all dark:rotate-0 dark:scale-100" />
						</Button>
					</TooltipTrigger>
					<TooltipContent>
						<p>Mudar tema</p>
					</TooltipContent>
				</Tooltip>
			</div>
		</header>
	);
}
