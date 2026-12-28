import {
	type CustomerOrderListQuery,
	customerOrderListQuerySchema,
} from "../../schemas/customer-order";

const DEFAULTS = customerOrderListQuerySchema.parse({});

export function parseListQuery(sp: URLSearchParams): CustomerOrderListQuery {
	const parsed = customerOrderListQuerySchema.safeParse({
		page: sp.has("page") ? Number(sp.get("page")) - 1 : undefined,
		pageSize: sp.get("pageSize") ?? undefined,
		sortBy: sp.get("sortBy") ?? undefined,
		sortDir: sp.get("sortDir") ?? undefined,
		search: sp.get("search") ?? undefined,
		itemStatus: sp.getAll("itemStatus"),
		paymentStatus: sp.getAll("paymentStatus"),
		catalogId: sp.get("catalogId") ?? undefined,
		manufacturerId: sp.get("manufacturerId") ?? undefined,
		orderedFrom: sp.get("orderedFrom") ?? undefined,
		orderedTo: sp.get("orderedTo") ?? undefined,
		overdueOnly: sp.get("overdueOnly") === "true" ? true : undefined,
		hideFinished: sp.get("hideFinished") === "false" ? false : undefined,
	});
	return parsed.success ? parsed.data : DEFAULTS;
}

function appendFilters(sp: URLSearchParams, q: CustomerOrderListQuery) {
	if (q.search) sp.set("search", q.search);
	for (const status of q.itemsStatus) {
		sp.append("itemsStatus", status);
	}
	for (const payment of q.paymentStatus) {
		sp.append("paymentStatus", payment);
	}
	// q.itemStatus.forEach((v) => sp.append("itemStatus", v));
	// q.paymentStatus.forEach((v) => sp.append("paymentStatus", v));
	if (q.catalogId) sp.set("catalogId", String(q.catalogId));
	if (q.manufacturerId) sp.set("manufacturerId", String(q.manufacturerId));
	if (q.orderedFrom) sp.set("orderedFrom", String(q.orderedFrom));
	if (q.orderedTo) sp.set("orderedTo", String(q.orderedTo));
}

/** URL da página: omite o que é padrão, para links curtos. */
export function toUrlParams(q: CustomerOrderListQuery): URLSearchParams {
	const sp = new URLSearchParams();
	if (q.page > 0) sp.set("page", String(q.page + 1));
	if (q.pageSize !== DEFAULTS.pageSize) sp.set("pageSize", String(q.pageSize));
	if (q.sortBy !== DEFAULTS.sortBy || q.sortDir !== DEFAULTS.sortDir) {
		sp.set("sortBy", String(q.sortBy));
		sp.set("sortDir", String(q.sortDir));
	}

	appendFilters(sp, q);
	if (q.overdueOnly) sp.set("overdueOnly", "true");
	if (!q.hideFinished) sp.set("hideFinished", "false");
	return sp;
}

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
	for (const status of q.itemsStatus) {
		sp.append("itemsStatus", status);
	}
	for (const payment of q.paymentStatus) {
		sp.append("paymentStatus", payment);
	}
	// q.itemStatus.forEach((v) => sp.append("itemStatus", v));
	// q.paymentStatus.forEach((v) => sp.append("paymentStatus", v));
	if (q.catalogId) sp.set("catalogId", String(q.catalogId));
	if (q.manufacturerId) sp.set("manufacturerId", String(q.manufacturerId));
	if (q.orderedFrom) sp.set("orderedFrom", String(q.orderedFrom));
	if (q.orderedTo) sp.set("orderedTo", String(q.orderedTo));
	return sp;
}
