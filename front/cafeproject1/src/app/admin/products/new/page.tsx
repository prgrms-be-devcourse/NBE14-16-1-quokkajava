import ProductForm from "@/components/admin/ProductForm";

export default function NewProductPage() {
  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">상품 등록</h1>
      <ProductForm />
    </section>
  );
}
