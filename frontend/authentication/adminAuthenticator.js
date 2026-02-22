window.addEventListener('load', async () => {
    const userData = JSON.parse(sessionStorage.getItem('userData'));

    if (!userData || userData.role !== 'admin') {
        window.location.href = '404.html'; // Redirect if role is not 'admin'
        return;
    } if (userData.username==null || userData.pincode ==     0 ){
        window.location.href = '../pages/saveAdminData.html'; // Redirect to save admin data page
    }

    console.log('Admin Data:', userData);

    try {
        const response = await fetch('http://localhost:8080/authentication/admin-page', {//ACM@b0nEeNvIronMENT4
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(userData),
        }); 
          if (response.ok) {
            const content = await response.json();
            document.getElementById('name').innerHTML += ' ' + content.employee_name;
            document.getElementById('email').innerHTML += ' ' + content.email;
        } else {
            console.log('Error Response:', response);
            window.location.href = '404.html'; // Redirect to error page
            throw new Error('Admin page fetch failed');
        }
    } catch (error) {
        console.error('Error:', error);
    }
});
