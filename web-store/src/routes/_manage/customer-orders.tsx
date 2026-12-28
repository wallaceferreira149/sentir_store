import { createFileRoute, stripSearchParams } from "@tanstack/react-router";
import { CustomerOrdersPage } from "@/features/management/pages/customer-orders";
import {
	customerOrderListQuerySchema,
	DEFAULT_LIST_QUERY,
} from "@/features/management/schemas/customer-order";

export const Route = createFileRoute("/_manage/customer-orders")({
	validateSearch: customerOrderListQuerySchema,
	search: {
		middlewares: [
			stripSearchParams({
				...DEFAULT_LIST_QUERY,
				itemsStatus: [...DEFAULT_LIST_QUERY.itemsStatus],
				paymentStatus: [...DEFAULT_LIST_QUERY.paymentStatus],
			}),
		],
	},
	component: CustomerOrdersPage,
});
