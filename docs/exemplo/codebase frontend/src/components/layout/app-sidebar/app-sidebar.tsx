"use-client";

import {
	Sidebar,
	SidebarContent,
	SidebarFooter,
	SidebarHeader,
	SidebarRail,
} from "@/components/ui/sidebar";
import { data } from "./data";
import { NavMain } from "./nav-main";
import { NavUser } from "./nav-user";

const userData = {
	user: {
		name: "Wallace",
		email: "m@example.com",
		avatar: "https://github.com/wallaceferreira149.png",
	},
};

export function AppSidebar({ ...props }: React.ComponentProps<typeof Sidebar>) {
	return (
		<Sidebar collapsible="icon" variant="inset" {...props}>
			<SidebarHeader>Logo</SidebarHeader>
			<SidebarContent>
				<NavMain items={data} />
				{/* <NavProjects projects={data.projects} /> */}
			</SidebarContent>
			<SidebarFooter>
				<NavUser user={userData.user} />
			</SidebarFooter>
			<SidebarRail />
		</Sidebar>
	);
}
