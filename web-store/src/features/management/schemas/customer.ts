import z from "zod";

export const customerSchema = z.object({
	id: z.number().int().positive(),
	name: z.string().min(1).max(160),
	phone: z.string().min(1).max(20),
	email: z.email().optional(),
	pix: z.string().optional(),
});

type Customer = z.infer<typeof customerSchema>;
