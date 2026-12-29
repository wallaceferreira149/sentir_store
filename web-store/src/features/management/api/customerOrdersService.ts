import { httpClient } from "@/api/httpClient";
import {
	type CustomerOrderListQuery,
	type CustomerOrderPage,
	customerOrderPageSchema,
} from "../schemas/customer-order";

// Aqui serão transformados os parâmetros da query em formato
// que será utilizado pelo navegador HTTP. Ou seja, os campos numéricos, boolean, etc,
// São convertidos para texto
export function toApiParams(q: CustomerOrderListQuery): URLSearchParams {
	const sp = new URLSearchParams({
		page: String(q.page),
		size: String(q.pageSize),
		sortBy: q.sortBy,
		sortDir: q.sortDir,
		overdueOnly: String(q.overdueOnly),
		hideFinished: String(q.hideFinished),
	});
	if (q.search) sp.set("search", q.search);
	q.itemsStatus.forEach((v) => {
		sp.append("itemStatus", v);
	});
	q.paymentStatus.forEach((v) => {
		sp.append("paymentStatus", v);
	});
	if (q.catalogId) sp.set("catalogId", String(q.catalogId));
	if (q.manufacturerId) sp.set("manufacturerId", String(q.manufacturerId));
	if (q.orderedFrom) sp.set("orderedFrom", String(q.orderedFrom));
	if (q.orderedTo) sp.set("orderedTo", String(q.orderedTo));
	return sp;
}

export const CustomerOrdersKey = (q: CustomerOrderListQuery) =>
	["customer-orders", q] as const;

export async function fetchCustomerOrders(
	q: CustomerOrderListQuery,
	signal?: AbortSignal,
): Promise<CustomerOrderPage> {
	if (import.meta.env.VITE_USE_MOCK === "true") {
		const { fetchCustomerOrdersMock } = await import("./mock-api");
		return fetchCustomerOrdersMock(q, signal);
	}

	// Usa /api/v1/ — o proxy do Vite encaminha /api/ -> http://localhost:8080
	// O /v1/ restante segue para o backend corretamente.
	const body = await httpClient.get<CustomerOrderPage>(
		`/api/v1/customer-orders?${toApiParams(q)}`,
		{ signal },
	);

	if (!body) {
		// Caso o backend retorne 204 No Content, retorna estrutura vazia
		return {
			content: [],
			number: q.page,
			size: q.pageSize,
			totalElements: 0,
			totalPages: 0,
		} as CustomerOrderPage;
	}

	return customerOrderPageSchema.parse(body);
}
