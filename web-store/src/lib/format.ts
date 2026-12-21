export function formatarTelefone(e164: string | null | undefined): string {
	if (!e164) return "";
	const digitos = e164.replace(/\D/g, "");
	if (digitos.length !== 13) return e164;
	const d = digitos.slice(2);
	return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}

export function mascararTelefone(valor: string): string {
	const d = valor.replace(/\D/g, "").slice(0, 11);
	if (d.length <= 2) return d;
	if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
	if (d.length <= 10)
		return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;
	return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}

const brl = new Intl.NumberFormat("pt-BR", {
	style: "currency",
	currency: "BRL",
});
const dateFmt = new Intl.DateTimeFormat("pt-BR", {
	day: "2-digit",
	month: "2-digit",
	year: "numeric",
});

export const formatCents = (cents: number) => brl.format(cents / 100);
export const formatDate = (iso: string) => dateFmt.format(new Date(iso));
export const isPast = (iso: string) => new Date(iso).getTime() < Date.now();
