import { Outlet } from "@tanstack/react-router";
import { SidebarInset, SidebarProvider } from "@/components/ui/sidebar";
import { SiteHeader } from "./nav-header";
import { AppSidebar } from "./sidebar";
export function ManagementLayout() {
	return (
		<div className="min-h-screen flex">
			<SidebarProvider
				style={
					{
						"--sidebar-width": "calc(var(--spacing) * 72)",
						"--header-height": "calc(var(--spacing) * 12)",
					} as React.CSSProperties
				}
			>
				<AppSidebar variant="inset" />
				<SidebarInset>
					<SiteHeader />
					<main className="flex flex-1 flex-col p-5">
						<Outlet />
					</main>
				</SidebarInset>
			</SidebarProvider>
		</div>
	);
}
