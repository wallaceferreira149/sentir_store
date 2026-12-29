import z from "zod";

const idSchema = z.number().int().positive();
const centsSchema = z.number().int();
const isoDateTimeSchema = z.iso.datetime();

// ---------- enums ----------
export const ORDER_ITEMS_STATUS = [
	"DRAFT",
	"CONFIRMED",
	"ORDERED",
	"SHIPPED",
	"RECEIVED",
	"READY_TO_DELIVERY",
	"DELIVERED",
	"CANCELLED",
	"RETURNED",
] as const;
export const orderItemsStatusSchema = z.enum(ORDER_ITEMS_STATUS);
export type OrderItemsStatus = z.infer<typeof orderItemsStatusSchema>;

export const ORDER_ITEM_STATUS_LABEL: Record<OrderItemsStatus, string> = {
	DRAFT: "Rascunho",
	CONFIRMED: "Confirmado",
	ORDERED: "Pedido feito ao fabricante",
	SHIPPED: "Expedido para loja",
	RECEIVED: "Recebido na loja",
	READY_TO_DELIVERY: "Pronto para entrega",
	DELIVERED: "Entregue ao cliente",
	RETURNED: "Devolvido",
	CANCELLED: "Cancelado",
};

export const CHANNELS = ["WHATSAPP", "ECOMMERCE"] as const;
export const channelSchema = z.enum(CHANNELS);
export type CustomerOrderChannel = z.infer<typeof channelSchema>;

export const CHANNEL_LABEL: Record<CustomerOrderChannel, string> = {
	WHATSAPP: "Whastapp",
	ECOMMERCE: "E-commerce",
};

export const PAYMENT_STATUS = [
	"NOT_DUE",
	"PENDING",
	"PARTIAL",
	"SETTLED",
] as const;
export const paymentStatusSchema = z.enum(PAYMENT_STATUS);
export type PaymentStatus = z.infer<typeof paymentStatusSchema>;

export const PAYMENT_STATUS_LABEL: Record<PaymentStatus, string> = {
	NOT_DUE: "Ainda não cobrado",
	PENDING: "Pendente",
	PARTIAL: "Parcial",
	SETTLED: "Quitado",
};

export const customerOrderItemRowSchema = z.object({
	id: idSchema,
	productId: idSchema,
	productCode: z.string().nullable().default(null),
	productName: z.string(),
	//TODO: retirar as info de catalogo do item
	catalogId: idSchema,
	catalogName: z.string(),
	photoUrl: z.string().nullable().default(null),
	color: z.string(),
	size: z.string(),
	quantity: z.number().int().positive(),
	unitPriceCents: centsSchema,
	discountCents: centsSchema,
	totalPriceCents: centsSchema,
	freightPriceCents: centsSchema,
	status: orderItemsStatusSchema,
	notes: z.string().nullable().default(null),
	confirmedAt: isoDateTimeSchema.nullable().default(null),
	promisedAt: isoDateTimeSchema.nullable().default(null),
	deliveredAt: isoDateTimeSchema.nullable().default(null),
});
export type CustomerOrderItemRow = z.infer<typeof customerOrderItemRowSchema>;

export const customerOrderRowSchema = z.object({
	id: idSchema,
	code: z.string(),
	customer: z.object({
		id: idSchema,
		name: z.string(),
		phone: z.string().nullable().default(null),
	}),
	orderedAt: isoDateTimeSchema,
	notes: z.string().nullable().default(null),
	//TODO: inserir o nome do fabricante e do catalogo no pedido do cliente
	// manufacturer: z.string(),
	// catalog: z.string(),

	// Agregados (calculados no backend, não refaça no frontend)
	itemsCount: z.number().int().nonnegative(),
	totalQuantity: z.number().int().nonnegative(),
	statusSummary: z.partialRecord(
		orderItemsStatusSchema,
		z.number().int().nonnegative(),
	),
	nextPromisedAt: isoDateTimeSchema.nullable().default(null), //a menor promessa de entrega entre os itens do pedido

	totalPriceCents: centsSchema,
	freightPriceCents: centsSchema,
	payableTotalCents: centsSchema,
	amountDueCents: centsSchema,
	amountPaidCents: centsSchema,
	outstandingBalanceCents: centsSchema,
	paymentStatus: paymentStatusSchema,
	profitCents: centsSchema,

	items: z.array(customerOrderItemRowSchema),
});

export type CustomerOrderRow = z.infer<typeof customerOrderRowSchema>;

export const customerOrderPageSchema = z.object({
	content: z.array(customerOrderRowSchema),
	number: z.number().int().nonnegative(),
	size: z.number().int().positive(),
	totalElements: z.number().int().nonnegative(),
	totalPages: z.number().int().nonnegative(),
});
export type CustomerOrderPage = z.infer<typeof customerOrderPageSchema>;

// ---------- Filtros, ordenação e paginação ----------

export const CUSTOMER_ORDER_SORT_FIELDS = [
	"orderAt",
	"code",
	"customerName",
	"totalPriceCents",
	"outstandingBalanceCents",
	"nextPromisedAt",
	"profitCents",
] as const;

// TODO: inserir valores padrões para consulta dos últimos 3 meses
export const customerOrderListQuerySchema = z.object({
	page: z.coerce.number().int().min(0).default(0),
	pageSize: z.coerce
		.number()
		.int()
		.refine((n) => [10, 20, 50].includes(n))
		.default(20),
	sortBy: z.enum(CUSTOMER_ORDER_SORT_FIELDS).default("orderAt"),
	sortDir: z.enum(["asc", "desc"]).default("desc"),
	search: z.coerce.string().trim().max(100).optional().catch(undefined),
	itemsStatus: z.array(orderItemsStatusSchema).default([]),
	paymentStatus: z.array(paymentStatusSchema).default([]),
	catalogId: z.coerce.number().int().positive().optional(),
	manufacturerId: z.coerce.number().int().positive().optional(),
	orderedFrom: z.iso.date().optional(),
	orderedTo: z.iso.date().optional(),
	overdueOnly: z.boolean().default(false),
	hideFinished: z.boolean().default(true),
});
export type CustomerOrderListQuery = z.infer<
	typeof customerOrderListQuerySchema
>;

export type SortField = (typeof CUSTOMER_ORDER_SORT_FIELDS)[number];
export const isSortField = (v: string): v is SortField =>
	(CUSTOMER_ORDER_SORT_FIELDS as readonly string[]).includes(v);

export const DEFAULT_LIST_QUERY: CustomerOrderListQuery =
	customerOrderListQuerySchema.parse({});
