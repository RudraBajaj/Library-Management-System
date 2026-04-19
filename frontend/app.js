const API_BASE = "http://localhost:8080/api";

// View Switching Logic
document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
        // Remove active class from all buttons
        document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
        // Add active class to clicked button
        e.currentTarget.classList.add('active');

        // Hide all views
        document.querySelectorAll('.view-container').forEach(view => view.classList.remove('active'));
        
        // Show target view
        const targetId = e.currentTarget.getAttribute('data-target');
        document.getElementById(targetId).classList.add('active');

        // Update Header Title
        const titleMap = {
            'view-books': 'Library Overview',
            'add-book': 'Add New Book',
            'issue-book': 'Issue Book',
            'return-book': 'Return Book'
        };
        document.getElementById('page-title').innerText = titleMap[targetId];

        // Fetch books if view books tab clicked
        if(targetId === 'view-books') {
            fetchBooks();
        }
    });
});

// Notifications
function showNotification(msg, isError = false) {
    const notif = document.getElementById('notification');
    notif.innerText = msg;
    notif.classList.remove('hidden', 'success', 'error');
    notif.classList.add(isError ? 'error' : 'success');
    
    // Hide after 3 seconds
    setTimeout(() => {
        notif.classList.add('hidden');
    }, 3000);
}

// Global fetch wrapper
async function apiCall(endpoint, method = 'GET', body = null) {
    try {
        const options = {
            method,
            headers: { 'Content-Type': 'application/json' }
        };
        if (body) {
            options.body = JSON.stringify(body);
        }
        
        const response = await fetch(API_BASE + endpoint, options);
        const data = await response.json();
        
        if (!response.ok) {
            throw new Error(data.error || 'Something went wrong');
        }
        
        return { success: true, data };
    } catch (err) {
        showNotification(err.message, true);
        return { success: false, error: err.message };
    }
}

// Fetch and display books
async function fetchBooks() {
    const tbody = document.getElementById('books-tbody');
    tbody.innerHTML = '<tr><td colspan="4" style="text-align: center;">Loading books...</td></tr>';
    
    const res = await apiCall('/books');
    if (res.success) {
        tbody.innerHTML = '';
        if (res.data.length === 0) {
             tbody.innerHTML = '<tr><td colspan="4" style="text-align: center;">No books found.</td></tr>';
             return;
        }

        res.data.forEach(book => {
            const tr = document.createElement('tr');
            
            const statusClass = book.available ? 'status-valid' : 'status-invalid';
            const statusText = book.available ? 'Available' : 'Issued';

            tr.innerHTML = `
                <td>#${book.book_id}</td>
                <td style="font-weight: 600;">${book.title}</td>
                <td>${book.author}</td>
                <td><span class="status-badge ${statusClass}">${statusText}</span></td>
            `;
            tbody.appendChild(tr);
        });
    }
}

// DOM Handlers for Forms
document.getElementById('add-book-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const title = document.getElementById('add-title').value;
    const author = document.getElementById('add-author').value;
    
    const res = await apiCall('/books', 'POST', { title, author });
    if (res.success) {
        showNotification(res.data.message);
        e.target.reset();
    }
});

document.getElementById('issue-book-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const book_id = document.getElementById('issue-id').value;
    const student_name = document.getElementById('issue-student').value;
    
    const res = await apiCall('/issue', 'POST', { book_id: parseInt(book_id), student_name });
    if (res.success) {
        showNotification(res.data.message);
        e.target.reset();
    }
});

document.getElementById('return-book-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const book_id = document.getElementById('return-id').value;
    
    const res = await apiCall('/return', 'POST', { book_id: parseInt(book_id) });
    if (res.success) {
        showNotification(res.data.message);
        e.target.reset();
    }
});

// Initial load
window.addEventListener('DOMContentLoaded', () => {
    fetchBooks();
});
