async function registerSeller(){
    const shopName = document.getElementById("businessName").value;
    const businessAddress = document.getElementById("businessAddress").value;
    const businessNumber = document.getElementById("phoneNumber").value;
    const bank = document.getElementById("paymentDetails").value;
    const business_regNo = document.getElementById("registrationNumber").value;
    
    const image1 = document.getElementById("img1").files[0];
   
   const form = new FormData();
   
   form.append("shopName",shopName);
   form.append("businessAddress",businessAddress);
   form.append("businessNumber",businessNumber);
   form.append("bank",bank);
   form.append("business_regNo",business_regNo);
   form.append("image1",image1);
    const response =  await fetch("SellerRegister",
    {
        method:"POST",
        body:form,
        
    }
    );
    
    if(response.ok){
        
    }
    
}