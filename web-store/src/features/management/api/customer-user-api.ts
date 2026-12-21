import {
	type CustomerOrderListQuery,
	customerOrderPageSchema,
} from "../schemas/customer-order";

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
	q.itemStatus.forEach((v) => {
		sp.append("itemStatus", v);
	});
	q.paymentStatus.forEach((v) => {
		sp.append("paymentStatus", v);
	});
	q.channel.forEach((v) => {
		sp.append("channel", v);
	});
	if (q.catalogId) sp.set("catalogId", String(q.catalogId));
	if (q.orderedFrom) sp.set("orderedFrom", String(q.orderedFrom));
	if (q.orderedTo) sp.set("orderedTo", String(q.orderedTo));
	return sp;
}

export const CustomerOrdersKey = (q: CustomerOrderListQuery) =>
	["customer-orders", q] as const;

export async function fetchCustomerOrders(
	q: CustomerOrderListQuery,
	signal?: AbortSignal,
) {
	if (import.meta.env.VITE_USE_MOCK === "true") {
		const { fetchCustomerOrdersMock } = await import("./mock-api");
		return fetchCustomerOrdersMock(q, signal);
	}

	const res = await fetch(`/api/customer-orders?${toApiParams(q)}`, {
		signal,
		credentials: "include",
	});
	if (!res.ok) throw new Error(`Erro ${res.status} ao carregar os pedidos`);
	return customerOrderPageSchema.parse(await res.json());
}

// export async function fetchCustomerOrders(
// 	q: CustomerOrderListQuery,
// 	signal?: AbortSignal,
// ) {
// 	const res = await fetch(`/api/v1/customer-orders?${toApiParams(q)}`, {
// 		signal,
// 		credentials: "include",
// 	});

// 	if (!res.ok) throw new Error(`Erro ${res.status} ao carregar os pedidos`);
// 	return customerOrderPageSchema.parse(await res.json());
// }
