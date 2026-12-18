import z from "zod";

export const customerSchema = z
	.object({
		id: z.number().int().positive(),
		name: z.string().min(1).max(160),
		phone: z.string().min(1).max(20),
		email: z.email(),
		pix: z.string(),
	})
	.partial();

export type Customer = z.infer<typeof customerSchema>;
