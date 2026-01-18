window.addEventListener("load", async function () {
  // Medium-light colors for bar charts
  const barColors = [
    'rgba(255, 99, 132, 0.85)',    // medium red
    'rgba(54, 162, 235, 0.85)',    // medium blue
    'rgba(255, 206, 86, 0.85)',    // medium yellow
    'rgba(75, 192, 192, 0.85)',    // medium teal
    'rgba(153, 102, 255, 0.85)',   // medium purple
    'rgba(255, 159, 64, 0.85)',    // medium orange
    'rgba(201, 203, 207, 0.85)',   // medium gray
    'rgba(99, 255, 132, 0.85)',    // medium green
  ];

  // Load overview data
  const totalSales = document.getElementById("totalSales");
  const orders = document.getElementById("orders");
  const totalCustomer = document.getElementById("tottalCustomer");

  try {
    const overviewResp = await fetch("OverView");
    if (overviewResp.ok) {
      const overviewJson = await overviewResp.json();
      if (overviewJson.status) {
        totalSales.innerHTML = "Rs." + overviewJson.totalRevenue + ".0";
        orders.innerHTML = overviewJson.totalOrders;
        totalCustomer.innerHTML = overviewJson.totalUsers;
      } else {
        console.error("Overview backend error:", overviewJson.error);
      }
    } else {
      console.error("Overview fetch error");
    }
  } catch (err) {
    console.error("Overview fetch failed:", err);
  }

  // Most Sold Products Chart
  try {
    const mostSoldResp = await fetch("MostSoldProductsServlet");
    if (mostSoldResp.ok) {
      const mostSoldJson = await mostSoldResp.json();
      if (mostSoldJson.status) {
        const ctx = document.getElementById('mostSoldProductsChart').getContext('2d');
        const backgroundColors = mostSoldJson.data.map((_, i) => barColors[i % barColors.length]);

        new Chart(ctx, {
          type: 'bar',
          data: {
            labels: mostSoldJson.labels,
            datasets: [{
              label: 'Quantity Sold',
              data: mostSoldJson.data,
              backgroundColor: backgroundColors
            }]
          },
          options: {
            responsive: true,
            scales: {
              y: { beginAtZero: true, stepSize: 1 }
            }
          }
        });
      } else {
        console.error("Most Sold Products backend error:", mostSoldJson.error);
      }
    } else {
      console.error("Most Sold Products fetch error");
    }
  } catch (err) {
    console.error("Most Sold Products fetch failed:", err);
  }

  // Customers By City Chart
  try {
    const customersByCityResp = await fetch("CustomersByCityServlet");
    if (customersByCityResp.ok) {
      const customersByCityJson = await customersByCityResp.json();
      if (customersByCityJson.status) {
        const ctx = document.getElementById('customersByCityChart').getContext('2d');
        const backgroundColors = customersByCityJson.data.map((_, i) => barColors[i % barColors.length]);

        new Chart(ctx, {
          type: 'bar',
          data: {
            labels: customersByCityJson.labels,
            datasets: [{
              label: 'Number of Customers',
              data: customersByCityJson.data,
              backgroundColor: backgroundColors
            }]
          },
          options: {
            responsive: true,
            scales: {
              y: { beginAtZero: true, stepSize: 1 }
            }
          }
        });
      } else {
        console.error("Customers By City backend error:", customersByCityJson.error);
      }
    } else {
      console.error("Customers By City fetch error");
    }
  } catch (err) {
    console.error("Customers By City fetch failed:", err);
  }

  // Orders Per Month Chart (Line)
  try {
    const ordersPerMonthResp = await fetch("OrdersPerMonthServlet");
    if (ordersPerMonthResp.ok) {
      const ordersPerMonthJson = await ordersPerMonthResp.json();
      if (ordersPerMonthJson.status) {
        const ctx = document.getElementById('ordersPerMonthChart').getContext('2d');
        new Chart(ctx, {
          type: 'line',
          data: {
            labels: ordersPerMonthJson.labels,
            datasets: [{
              label: 'Orders',
              data: ordersPerMonthJson.data,
              borderColor: 'rgba(54, 162, 235, 0.9)',  // richer blue
              backgroundColor: 'rgba(54, 162, 235, 0.4)',  // lighter fill
              fill: true,
              tension: 0.3,
              pointRadius: 5
            }]
          },
          options: {
            responsive: true,
            scales: {
              y: { beginAtZero: true, stepSize: 1 }
            }
          }
        });
      } else {
        console.error("Orders Per Month backend error:", ordersPerMonthJson.error);
      }
    } else {
      console.error("Orders Per Month fetch error");
    }
  } catch (err) {
    console.error("Orders Per Month fetch failed:", err);
  }

  // Revenue By Category Chart (Pie)
  try {
    const revenueByCategoryResp = await fetch("RevenueByCategoryServlet");
    if (revenueByCategoryResp.ok) {
      const revenueByCategoryJson = await revenueByCategoryResp.json();
      if (revenueByCategoryJson.status) {
        const ctx = document.getElementById('revenueByCategoryChart').getContext('2d');

        const pieColors = [
          '#FF6F61',  // medium-light coral red
          '#4A90E2',  // medium blue
          '#F8E71C',  // bright yellow
          '#50E3C2',  // medium teal
          '#B085F5',  // medium purple
          '#F5A623',  // medium orange
          '#CCCCCC',  // medium gray
          '#7ED321',  // medium green
          '#4A90E2',
          '#F8E71C',
        ];

        const backgroundColors = revenueByCategoryJson.data.map((_, i) => pieColors[i % pieColors.length]);

        new Chart(ctx, {
          type: 'pie',
          data: {
            labels: revenueByCategoryJson.labels,
            datasets: [{
              label: 'Revenue',
              data: revenueByCategoryJson.data,
              backgroundColor: backgroundColors,
              borderColor: '#fff',
              borderWidth: 1
            }]
          },
          options: {
            responsive: true,
            plugins: {
              legend: {
                position: 'right',
              }
            }
          }
        });
      } else {
        console.error("Revenue By Category backend error:", revenueByCategoryJson.error);
      }
    } else {
      console.error("Revenue By Category fetch error");
    }
  } catch (err) {
    console.error("Revenue By Category fetch failed:", err);
  }
});
