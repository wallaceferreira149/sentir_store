import {
	type CustomerOrderChannel,
	type CustomerOrderItemRow,
	type CustomerOrderRow,
	customerOrderRowSchema,
	type OrderItemsStatus,
	type PaymentStatus,
} from "../schemas/customer-order";

// ---------- Catálogos, produtos e clientes fictícios ----------

const CATALOGS = {
	1: "Verão 2027 · Malharia Aurora",
	2: "Meia-estação · Ateliê Bela",
} as const;

type ProductSeed = {
	code: string;
	name: string;
	catalogId: 1 | 2;
	cost: number; // centavos
	commission: number; // %
	photo: string | null; // seed do picsum; null testa o fallback sem foto
};

const PRODUCTS: Record<number, ProductSeed> = {
	1: {
		code: "VF-101",
		name: "Vestido midi floral",
		catalogId: 1,
		cost: 8900,
		commission: 35,
		photo: "vestido-midi",
	},
	2: {
		code: "BL-102",
		name: "Blusa cropped canelada",
		catalogId: 1,
		cost: 3900,
		commission: 40,
		photo: "blusa-cropped",
	},
	3: {
		code: "CL-103",
		name: "Calça wide leg linho",
		catalogId: 1,
		cost: 11900,
		commission: 35,
		photo: "calca-wide",
	},
	4: {
		code: "SH-104",
		name: "Short alfaiataria",
		catalogId: 1,
		cost: 6500,
		commission: 38,
		photo: null,
	},
	5: {
		code: "CJ-105",
		name: "Conjunto tricot",
		catalogId: 1,
		cost: 15900,
		commission: 30,
		photo: "conjunto-tricot",
	},
	6: {
		code: "CM-106",
		name: "Camisa oversized",
		catalogId: 1,
		cost: 7200,
		commission: 40,
		photo: "camisa-oversized",
	},
	7: {
		code: "SA-201",
		name: "Saia plissada",
		catalogId: 2,
		cost: 6900,
		commission: 38,
		photo: "saia-plissada",
	},
	8: {
		code: "MC-202",
		name: "Macacão pantalona",
		catalogId: 2,
		cost: 13500,
		commission: 32,
		photo: "macacao-pantalona",
	},
	9: {
		code: "CD-203",
		name: "Cardigan tricot",
		catalogId: 2,
		cost: 9800,
		commission: 35,
		photo: "cardigan-tricot",
	},
	10: {
		code: "BD-204",
		name: "Body manga longa",
		catalogId: 2,
		cost: 3200,
		commission: 45,
		photo: null,
	},
	11: {
		code: "JQ-205",
		name: "Jaqueta jeans",
		catalogId: 2,
		cost: 14900,
		commission: 30,
		photo: "jaqueta-jeans",
	},
	12: {
		code: "VL-206",
		name: "Vestido longo estampado",
		catalogId: 2,
		cost: 12900,
		commission: 35,
		photo: "vestido-longo",
	},
};

const CUSTOMERS = [
	{ id: 1, name: "Ana Paula Ribeiro", phone: "(65) 99912-3401" },
	{ id: 2, name: "Beatriz Souza", phone: "(65) 99834-1120" },
	{ id: 3, name: "Camila Ferreira", phone: "(65) 99701-8842" },
	{ id: 4, name: "Daniela Costa", phone: "(65) 99655-2037" },
	{ id: 5, name: "Eduarda Lima", phone: null },
	{ id: 6, name: "Fernanda Alves", phone: "(65) 99588-7416" },
	{ id: 7, name: "Gabriela Martins", phone: "(65) 99472-9053" },
	{ id: 8, name: "Helena Rocha", phone: "(65) 99361-5528" },
	{ id: 9, name: "Isabela Nunes", phone: "(65) 99247-6609" },
	{ id: 10, name: "Juliana Barros", phone: "(65) 99130-4471" },
	{ id: 11, name: "Karina Teixeira", phone: null },
	{ id: 12, name: "Larissa Mendes", phone: "(65) 99019-3385" },
	{ id: 13, name: "Mariana Duarte", phone: "(65) 98907-2216" },
	{ id: 14, name: "Natália Pires", phone: "(65) 98896-1740" },
];

// ---------- Descrição compacta dos pedidos (do mais antigo ao mais novo) ----------

type Extra = { discount?: number; promised?: number; notes?: string };
// [produto, cor, tamanho, quantidade, status, extras]
type ItemSeed = [
	product: number,
	color: string,
	size: string,
	qty: number,
	status: OrderItemsStatus,
	extra?: Extra,
];

type OrderSeed = {
	customer: number; // índice em CUSTOMERS
	channel: CustomerOrderChannel;
	daysAgo: number;
	paid: "none" | "partial" | "full" | number; // número = valor em centavos (ex.: adiantamento)
	notes?: string;
	items: ItemSeed[];
};

const SEEDS: OrderSeed[] = [
	// Finalizados (somem com hideFinished=true)
	{
		customer: 0,
		channel: "WHATSAPP",
		daysAgo: 62,
		paid: "full",
		items: [
			[1, "azul", "M", 1, "DELIVERED"],
			[10, "preto", "P", 2, "DELIVERED"],
		],
	},
	{
		customer: 1,
		channel: "ECOMMERCE",
		daysAgo: 60,
		paid: "full",
		items: [[3, "bege", "38", 1, "DELIVERED"]],
	},
	{
		customer: 2,
		channel: "WHATSAPP",
		daysAgo: 58,
		paid: "full",
		items: [
			[5, "off white", "M", 1, "DELIVERED", { discount: 1500 }],
			[9, "caramelo", "M", 1, "DELIVERED"],
		],
	},
	{
		customer: 3,
		channel: "WHATSAPP",
		daysAgo: 55,
		paid: "full",
		notes: "Revenda: retirar na loja",
		items: [
			[2, "branco", "P", 3, "DELIVERED"],
			[2, "preto", "M", 3, "DELIVERED"],
			[6, "azul", "G", 2, "DELIVERED"],
		],
	},
	{
		customer: 4,
		channel: "ECOMMERCE",
		daysAgo: 50,
		paid: "full",
		items: [
			[12, "verde", "M", 1, "CANCELLED"],
			[7, "preto", "P", 1, "DELIVERED"],
		],
	},
	{
		customer: 5,
		channel: "WHATSAPP",
		daysAgo: 45,
		paid: "full",
		items: [[8, "terracota", "M", 1, "DELIVERED"]],
	},
	{
		customer: 6,
		channel: "WHATSAPP",
		daysAgo: 40,
		paid: "full",
		items: [
			[11, "jeans claro", "M", 1, "DELIVERED", { notes: "Barra ajustada" }],
		],
	},
	{
		customer: 7,
		channel: "ECOMMERCE",
		daysAgo: 38,
		paid: "full",
		items: [
			[4, "areia", "40", 1, "DELIVERED"],
			[10, "branco", "M", 1, "DELIVERED"],
		],
	},
	{
		customer: 8,
		channel: "WHATSAPP",
		daysAgo: 35,
		paid: "none",
		items: [[1, "vermelho", "P", 1, "CANCELLED"]],
	},

	// Na loja: o que o lojista precisa separar e entregar
	{
		customer: 9,
		channel: "WHATSAPP",
		daysAgo: 30,
		paid: "partial",
		items: [
			[3, "preto", "40", 1, "RECEIVED"],
			[6, "branco", "M", 1, "DELIVERED"],
		],
	},
	{
		customer: 10,
		channel: "ECOMMERCE",
		daysAgo: 28,
		paid: "none",
		items: [[5, "verde", "P", 1, "RECEIVED"]],
	},
	{
		customer: 11,
		channel: "WHATSAPP",
		daysAgo: 26,
		paid: "full",
		items: [
			[9, "cinza", "G", 1, "RECEIVED"],
			[7, "marrom", "M", 1, "RECEIVED"],
		],
	},

	// Enviados (um atrasado)
	{
		customer: 12,
		channel: "WHATSAPP",
		daysAgo: 24,
		paid: "none",
		items: [
			[12, "azul", "M", 1, "SHIPPED", { promised: -2 }],
			[2, "rosa", "P", 2, "SHIPPED", { promised: -2 }],
		],
	},
	{
		customer: 13,
		channel: "ECOMMERCE",
		daysAgo: 22,
		paid: "partial",
		items: [[8, "preto", "M", 1, "SHIPPED", { promised: 3 }]],
	},
	{
		customer: 0,
		channel: "WHATSAPP",
		daysAgo: 20,
		paid: "none",
		items: [
			[1, "verde", "M", 1, "SHIPPED", { promised: 5 }],
			[11, "jeans escuro", "P", 1, "RECEIVED"],
		],
	},

	// Pedidos ao fabricante
	{
		customer: 1,
		channel: "WHATSAPP",
		daysAgo: 18,
		paid: "none",
		items: [
			[10, "preto", "P", 4, "ORDERED", { promised: 10 }],
			[10, "branco", "M", 4, "ORDERED", { promised: 10 }],
			[2, "preto", "G", 3, "ORDERED", { promised: 10 }],
		],
	},
	{
		customer: 2,
		channel: "ECOMMERCE",
		daysAgo: 16,
		paid: "none",
		items: [[4, "preto", "38", 1, "ORDERED", { promised: 12 }]],
	},
	{
		customer: 3,
		channel: "WHATSAPP",
		daysAgo: 15,
		paid: "none",
		items: [
			[6, "listrado", "M", 1, "ORDERED", { promised: 12 }],
			[3, "bege", "42", 1, "SHIPPED", { promised: -1 }],
		],
	},

	// Confirmados (um com adiantamento: saldo negativo = crédito)
	{
		customer: 4,
		channel: "WHATSAPP",
		daysAgo: 14,
		paid: 5000,
		items: [[12, "estampado", "P", 1, "CONFIRMED"]],
	},
	{
		customer: 5,
		channel: "ECOMMERCE",
		daysAgo: 12,
		paid: "none",
		items: [
			[9, "verde", "M", 1, "CONFIRMED"],
			[7, "bege", "M", 1, "CONFIRMED"],
		],
	},
	{
		customer: 6,
		channel: "WHATSAPP",
		daysAgo: 11,
		paid: "none",
		items: [[5, "preto", "M", 1, "CONFIRMED", { discount: 2000 }]],
	},
	{
		customer: 7,
		channel: "WHATSAPP",
		daysAgo: 9,
		paid: "none",
		items: [
			[
				11,
				"jeans",
				"G",
				1,
				"CONFIRMED",
				{ notes: "Cliente pediu bolso extra" },
			],
		],
	},
	{
		customer: 8,
		channel: "WHATSAPP",
		daysAgo: 8,
		paid: "none",
		items: [
			[1, "azul", "G", 1, "CONFIRMED"],
			[1, "azul", "M", 1, "CANCELLED"],
		],
	},
	{
		customer: 9,
		channel: "ECOMMERCE",
		daysAgo: 7,
		paid: "none",
		items: [[3, "preto", "38", 1, "CONFIRMED"]],
	},

	// Rascunhos (a cliente ainda está escolhendo)
	{
		customer: 10,
		channel: "WHATSAPP",
		daysAgo: 5,
		paid: "none",
		items: [
			[8, "terracota", "P", 1, "DRAFT"],
			[10, "preto", "G", 2, "DRAFT"],
		],
	},
	{
		customer: 11,
		channel: "WHATSAPP",
		daysAgo: 4,
		paid: "none",
		items: [[2, "branco", "M", 2, "DRAFT"]],
	},
	{
		customer: 12,
		channel: "ECOMMERCE",
		daysAgo: 3,
		paid: "none",
		items: [[12, "verde", "G", 1, "DRAFT"]],
	},
	{
		customer: 13,
		channel: "WHATSAPP",
		daysAgo: 2,
		paid: "none",
		items: [
			[6, "azul", "P", 1, "DRAFT"],
			[4, "preto", "40", 1, "DRAFT"],
			[9, "caramelo", "P", 1, "DRAFT"],
		],
	},
	{
		customer: 0,
		channel: "WHATSAPP",
		daysAgo: 1,
		paid: "none",
		notes: "Aguardando cliente confirmar tamanho",
		items: [[7, "preto", "G", 1, "DRAFT"]],
	},
	{
		customer: 1,
		channel: "ECOMMERCE",
		daysAgo: 0,
		paid: "none",
		items: [[5, "off white", "P", 1, "DRAFT"]],
	},
];

// ---------- Construção (mesmas regras do backend) ----------

const DAY = 86_400_000;
const NOW = Date.now(); // datas relativas a hoje: "atrasado" continua atrasado
const at = (days: number) => new Date(NOW + days * DAY).toISOString();

const BILLABLE: OrderItemsStatus[] = ["SHIPPED", "RECEIVED", "DELIVERED"]; // frete já conhecido
const FREIGHT_PER_PIECE_CENTS = 350;

let nextItemId = 1;

function buildItem(
	[productKey, color, size, qty, status, extra = {}]: ItemSeed,
	daysAgo: number,
) {
	const p = PRODUCTS[productKey];
	const unitPrice = p.cost + Math.round((p.cost * p.commission) / 100);
	const discount = extra.discount ?? 0;

	const row: CustomerOrderItemRow = {
		id: nextItemId++,
		productId: productKey,
		productCode: p.code,
		productName: p.name,
		catalogId: p.catalogId,
		catalogName: CATALOGS[p.catalogId],
		photoUrl: p.photo ? `https://picsum.photos/seed/${p.photo}/96/96` : null,
		color,
		size,
		quantity: qty,
		unitPriceCents: unitPrice,
		discountCents: discount,
		totalPriceCents: unitPrice * qty - discount,
		freightPriceCents: BILLABLE.includes(status)
			? qty * FREIGHT_PER_PIECE_CENTS
			: 0,
		status,
		notes: extra.notes ?? null,
		confirmedAt:
			status === "DRAFT" || status === "CANCELLED" ? null : at(1 - daysAgo),
		promisedAt: extra.promised !== undefined ? at(extra.promised) : null,
		deliveredAt: status === "DELIVERED" ? at(-Math.max(daysAgo - 20, 1)) : null,
	};
	return { row, profit: (unitPrice - p.cost) * qty - discount };
}

const sum = <T>(list: T[], pick: (t: T) => number) =>
	list.reduce((acc, t) => acc + pick(t), 0);

function buildOrder(seed: OrderSeed, index: number): CustomerOrderRow {
	const built = seed.items.map((item) => buildItem(item, seed.daysAgo));
	const items = built.map((b) => b.row);
	const active = built.filter((b) => b.row.status !== "CANCELLED");

	const totalPrice = sum(active, (b) => b.row.totalPriceCents);
	const freight = sum(active, (b) => b.row.freightPriceCents);
	const due = sum(
		active.filter((b) => BILLABLE.includes(b.row.status)),
		(b) => b.row.totalPriceCents + b.row.freightPriceCents,
	);
	const paid =
		typeof seed.paid === "number"
			? seed.paid
			: seed.paid === "full"
				? due
				: seed.paid === "partial"
					? Math.floor(due / 2 / 100) * 100
					: 0;
	const outstanding = due - paid;

	let paymentStatus: PaymentStatus;
	if (due === 0) paymentStatus = "NOT_DUE";
	else if (outstanding <= 0) paymentStatus = "SETTLED";
	else if (paid > 0) paymentStatus = "PARTIAL";
	else paymentStatus = "PENDING";

	const statusSummary: CustomerOrderRow["statusSummary"] = {};
	for (const item of items)
		statusSummary[item.status] = (statusSummary[item.status] ?? 0) + 1;

	const nextPromisedAt =
		active
			.map((b) => b.row)
			.filter((i) => i.status !== "DELIVERED" && i.promisedAt)
			.map((i) => i.promisedAt as string)
			.sort()[0] ?? null;

	return {
		id: index + 1,
		code: `PED-${String(index + 1).padStart(5, "0")}`,
		customer: CUSTOMERS[seed.customer],
		channel: seed.channel,
		orderedAt: at(-seed.daysAgo),
		notes: seed.notes ?? null,
		itemsCount: items.length,
		totalQuantity: sum(active, (b) => b.row.quantity),
		statusSummary,
		nextPromisedAt,
		totalPriceCents: totalPrice,
		freightPriceCents: freight,
		payableTotalCents: totalPrice + freight,
		amountDueCents: due,
		amountPaidCents: paid,
		outstandingBalanceCents: outstanding,
		paymentStatus,
		profitCents: sum(active, (b) => b.profit),
		items,
	};
}

// parse() garante que o mock respeita o contrato; se divergir do schema, falha aqui
export const CUSTOMER_ORDERS_DATA: CustomerOrderRow[] = customerOrderRowSchema
	.array()
	.parse(SEEDS.map(buildOrder));
