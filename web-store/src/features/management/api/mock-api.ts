import type {
	CustomerOrderListQuery,
	CustomerOrderPage,
	CustomerOrderRow,
	SortField,
} from "../schemas/customer-order";
import { CUSTOMER_ORDERS_DATA } from "../types/customer-orders-data";

const LATENCY_MS = 400;

function delay(ms: number, signal?: AbortSignal) {
	return new Promise<void>((resolve, reject) => {
		const id = setTimeout(resolve, ms);
		signal?.addEventListener(
			"abort",
			() => {
				clearTimeout(id);
				reject(signal.reason);
			},
			{ once: true },
		);
	});
}

const normalize = (s: string) =>
	s
		.normalize("NFD")
		.replace(/\p{Diacritic}/gu, "")
		.toLowerCase();

const isFinished = (o: CustomerOrderRow) =>
	o.items.length > 0 &&
	o.items.every((i) => i.status === "DELIVERED" || i.status === "CANCELLED");

const SORT_VALUE: Record<
	SortField,
	(o: CustomerOrderRow) => string | number | null
> = {
	orderAt: (o) => o.orderedAt,
	code: (o) => o.code,
	customerName: (o) => o.customer.name,
	totalPriceCents: (o) => o.totalPriceCents,
	outstandingBalanceCents: (o) => o.outstandingBalanceCents,
	nextPromisedAt: (o) => o.nextPromisedAt,
	profitCents: (o) => o.profitCents,
};

function matches(o: CustomerOrderRow, q: CustomerOrderListQuery): boolean {
	if (q.hideFinished && isFinished(o)) return false;

	if (q.search) {
		const s = normalize(q.search);
		if (
			!normalize(o.code).includes(s) &&
			!normalize(o.customer.name).includes(s)
		)
			return false;
	}
	if (
		q.itemStatus.length &&
		!o.items.some((i) => q.itemStatus.includes(i.status))
	)
		return false;
	if (q.paymentStatus.length && !q.paymentStatus.includes(o.paymentStatus))
		return false;
	if (q.channel.length && !q.channel.includes(o.channel)) return false;
	if (q.catalogId && !o.items.some((i) => i.catalogId === q.catalogId))
		return false;

	const day = o.orderedAt.slice(0, 10);
	if (q.orderedFrom && day < q.orderedFrom) return false;
	if (q.orderedTo && day > q.orderedTo) return false;

	if (
		q.overdueOnly &&
		!(o.nextPromisedAt && new Date(o.nextPromisedAt).getTime() < Date.now())
	)
		return false;
	return true;
}

function compare(
	a: string | number | null,
	b: string | number | null,
	dir: "asc" | "desc",
) {
	if (a === null && b === null) return 0;
	if (a === null) return 1; // nulos sempre no fim, em qualquer direção
	if (b === null) return -1;
	const result =
		typeof a === "number" && typeof b === "number"
			? a - b
			: String(a).localeCompare(String(b), "pt-BR");
	return dir === "asc" ? result : -result;
}

export async function fetchCustomerOrdersMock(
	q: CustomerOrderListQuery,
	signal?: AbortSignal,
): Promise<CustomerOrderPage> {
	await delay(LATENCY_MS, signal);

	const pick = SORT_VALUE[q.sortBy];
	const filtered = CUSTOMER_ORDERS_DATA.filter((o) => matches(o, q)).sort(
		(a, b) => compare(pick(a), pick(b), q.sortDir),
	);

	const start = q.page * q.pageSize;
	return {
		content: filtered.slice(start, start + q.pageSize),
		number: q.page,
		size: q.pageSize,
		totalElements: filtered.length,
		totalPages: Math.ceil(filtered.length / q.pageSize),
	};
}
