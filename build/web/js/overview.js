//function loadData(){
//   
//    loadDataInBox();
//}

window.addEventListener("load", async function () {
  
    const totalSales = document.getElementById("totalSales");
    const orders = document.getElementById("orders");
    const tottalCustomer = document.getElementById("tottalCustomer");
    
    const response  = await fetch("OverView");
    
    if(response.ok){
        const json = await response.json();
        if(json.status){
            totalSales.innerHTML = "Rs." + json.totalRevenue+".0";
            orders.innerHTML = "" + json.totalOrders;
            tottalCustomer.innerHTML = "" + json.totalUsers;
        }
    }

const response2  = await fetch("SalesChart");
    const ctx = document.getElementById('myChart');

 if (response2.ok) {
    const json = await response2.json();

    if (json.status) {
        const labels = json.labels;
        const data = json.data;

        const ctx = document.getElementById('myChart').getContext('2d');
new Chart(ctx, {
    type: 'line',
    data: {
        labels: labels,
        datasets: [{
            label: 'Total Revenue',
            data: data,
            borderWidth: 2,
            fill: false,
            tension: 0.3,
            borderColor: 'blue'
        }]
    },
    options: {
        responsive: true,
       
        scales: {
            y: {
                beginAtZero: true,
                title: {
                    display: true,
                    text: 'Revenue (LKR)'
                }
            },
            x: {
                title: {
                    display: true,
                    text: 'Date'
                }
            }
        }
    }
});

    } else {
        console.error("Backend Error:", json.error);
    }
} else {
    console.error("Fetch Error");
}
});
