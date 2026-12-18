import { createFileRoute } from "@tanstack/react-router";
import { CustomerOrdersPage } from "@/features/management/pages/customer-orders";

export const Route = createFileRoute("/_manage/customer-orders")({
	component: CustomerOrdersPage,
});
