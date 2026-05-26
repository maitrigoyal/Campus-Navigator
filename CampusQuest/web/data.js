const campusData = {
    locations: [
        { id: "main_gate", name: "Main Gate", type: "Entrance", timings: "24x7", capacity: 100, contact: "Security: 999", x: 400, y: 550 },
        { id: "admin_block", name: "Administrative Block", type: "Admin", timings: "09:00-17:00", capacity: 200, contact: "Admin Office: 101", x: 400, y: 450 },
        { id: "lib", name: "Central Library", type: "Academic", timings: "08:00-22:00", capacity: 500, contact: "Librarian: 102", x: 300, y: 350 },
        { id: "canteen", name: "Student Canteen", type: "Food", timings: "07:30-21:00", capacity: 150, contact: "Canteen Mgr: 103", x: 500, y: 350 },
        { id: "cs_dept", name: "Computer Science Department", type: "Academic", timings: "08:00-18:00", capacity: 800, contact: "HOD CS: 104", x: 200, y: 200 },
        { id: "ece_dept", name: "Electronics Department", type: "Academic", timings: "08:00-18:00", capacity: 700, contact: "HOD ECE: 105", x: 400, y: 200 },
        { id: "auditorium", name: "Main Auditorium", type: "Event", timings: "On Event", capacity: 1000, contact: "Event Coord: 106", x: 600, y: 200 },
        { id: "sports_complex", name: "Sports Complex", type: "Recreation", timings: "06:00-20:00", capacity: 300, contact: "Sports Coach: 107", x: 600, y: 450 },
        { id: "hostel_a", name: "Boys Hostel A", type: "Accommodation", timings: "24x7", capacity: 400, contact: "Warden A: 108", x: 100, y: 500 },
        { id: "hostel_b", name: "Girls Hostel B", type: "Accommodation", timings: "24x7", capacity: 400, contact: "Warden B: 109", x: 700, y: 500 }
    ],
    edges: [
        { source: "main_gate", target: "admin_block", distance: 100 },
        { source: "main_gate", target: "hostel_a", distance: 350 },
        { source: "main_gate", target: "hostel_b", distance: 350 },
        { source: "admin_block", target: "lib", distance: 150 },
        { source: "admin_block", target: "canteen", distance: 150 },
        { source: "admin_block", target: "sports_complex", distance: 250 },
        { source: "lib", target: "cs_dept", distance: 180 },
        { source: "lib", target: "ece_dept", distance: 150 },
        { source: "canteen", target: "ece_dept", distance: 180 },
        { source: "canteen", target: "auditorium", distance: 150 },
        { source: "cs_dept", target: "ece_dept", distance: 200 },
        { source: "ece_dept", target: "auditorium", distance: 220 },
        { source: "auditorium", target: "sports_complex", distance: 280 },
        { source: "hostel_a", target: "cs_dept", distance: 400 },
        { source: "hostel_b", target: "sports_complex", distance: 100 }
    ]
};
