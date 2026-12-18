import z from "zod";

export const storeSchema = z
	.object({
		id: z.number().int().positive(),
		name: z.string().min(1).max(160),
		phone: z.string().min(1).max(20),
		email: z.email(),
		cnpj: z.string().min(1).max(20),
		pix: z.string().min(1).max(77),
		address: z.string().min(1).max(255),
	})
	.partial();
export type Store = z.infer<typeof storeSchema>;
