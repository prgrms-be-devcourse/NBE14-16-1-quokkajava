import MyOrders from "@/components/order/MyOrders";

export default function MyOrdersPage() {
  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">내 주문</h1>
      <MyOrders />
    </section>
  );
}