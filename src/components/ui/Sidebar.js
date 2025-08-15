import React from 'react';
import { NavLink } from 'react-router-dom';
import Drawer from '@mui/material/Drawer';
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemButton from '@mui/material/ListItemButton';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListItemText from '@mui/material/ListItemText';
import Divider from '@mui/material/Divider';
import Typography from '@mui/material/Typography';
import IconButton from '@mui/material/IconButton';
import Tooltip from '@mui/material/Tooltip';
import Box from '@mui/material/Box';
import { ShowChart, Visibility, AccountBalance, Person, Menu as MenuIcon, Store } from '@mui/icons-material';
import { useEffect, useState } from 'react';

const NYSEOpenIndicator = () => {
  const [open, setOpen] = useState(null);

  useEffect(() => {
    let timer;
    const fetchStatus = async () => {
      try {
        // Free endpoint alternative: WorldTimeAPI + local NY time to compute window.
        const resp = await fetch('https://worldtimeapi.org/api/timezone/America/New_York');
        const data = await resp.json();
        if (!data || !data.datetime) throw new Error('Time API failed');
        // Parse hour/minute from the NY local datetime string to avoid TZ conversion issues
        const dt = String(data.datetime);
        const timePart = dt.split('T')[1] || '';
        const hh = parseInt(timePart.slice(0, 2) || '0', 10);
        const mm = parseInt(timePart.slice(3, 5) || '0', 10);
        const day = new Date(dt).getDay(); // still okay to use for weekday
        // NYSE hours: 09:30-16:00 local time, Mon-Fri
        const total = hh * 60 + mm;
        const isWeekday = day >= 1 && day <= 5;
        const isOpen = isWeekday && total >= (9 * 60 + 30) && total < (16 * 60);
        setOpen(isOpen);
      } catch (e) { setOpen(null); }
    };
    fetchStatus();
    timer = setInterval(fetchStatus, 60000);
    return () => clearInterval(timer);
  }, []);

  return (
    <Typography variant="caption" color={open === null ? 'text.secondary' : (open ? 'success.main' : 'error.main')}>
      {open === null ? 'NYSE status: unknown' : open ? 'NYSE: Open' : 'NYSE: Closed'}
    </Typography>
  );
};

const Sidebar = ({ isOpen, setIsOpen }) => {
  const topItems = [
    { path: '/', icon: <ShowChart color="primary" />, label: 'Dashboard', description: 'Market overview' },
    { path: '/marketplace', icon: <Store color="primary" />, label: 'Marketplace', description: 'Discover stocks' },
    { path: '/portfolio', icon: <AccountBalance color="primary" />, label: 'Portfolio', description: 'Your holdings' },
    { path: '/watchlist', icon: <Visibility color="primary" />, label: 'Watchlist', description: 'Track favorites' }
  ];

  const drawerWidth = isOpen ? 280 : 80;

  return (
    <Drawer
      variant="permanent"
      open={isOpen}
      PaperProps={{ sx: { width: drawerWidth, borderRight: (t) => `1px solid ${t.palette.divider}`, overflowX: 'hidden' } }}
    >
      <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: isOpen ? 'space-between' : 'center', p: 1.5 }}>
        {isOpen && (
          <Typography variant="h6" sx={{ fontWeight: 700 }}>ProTrade</Typography>
        )}
        <Tooltip title={isOpen ? 'Collapse' : 'Expand'}>
          <IconButton onClick={() => setIsOpen(!isOpen)} size="small">
            <MenuIcon />
          </IconButton>
        </Tooltip>
      </Box>
      <Divider />
      <List sx={{ px: 1 }}>
        {topItems.map((item) => (
          <ListItem key={item.path} disablePadding sx={{ display: 'block' }}>
            <NavLink to={item.path} style={{ textDecoration: 'none', color: 'inherit' }} onClick={() => window.innerWidth <= 768 && setIsOpen(false)}>
              {({ isActive }) => (
                <ListItemButton sx={{
                  minHeight: 48,
                  justifyContent: isOpen ? 'initial' : 'center',
                  px: 2,
                  borderRadius: 2,
                  my: 0.5,
                  bgcolor: isActive ? 'action.selected' : 'transparent'
                }}>
                  <ListItemIcon sx={{ minWidth: 0, mr: isOpen ? 2 : 'auto', justifyContent: 'center' }}>
                    {item.icon}
                  </ListItemIcon>
                  {isOpen && (
                    <ListItemText primary={item.label} secondary={item.description} primaryTypographyProps={{ fontWeight: 600 }} />
                  )}
                </ListItemButton>
              )}
            </NavLink>
          </ListItem>
        ))}
      </List>
      <Box sx={{ flexGrow: 1 }} />
      <Divider />
      <List>
        <ListItem disablePadding sx={{ display: 'block' }}>
          <NavLink to="/profile" style={{ textDecoration: 'none', color: 'inherit' }} onClick={() => window.innerWidth <= 768 && setIsOpen(false)}>
            {({ isActive }) => (
              <ListItemButton sx={{ minHeight: 48, justifyContent: isOpen ? 'initial' : 'center', px: 2, borderRadius: 2, my: 0.5, bgcolor: isActive ? 'action.selected' : 'transparent' }}>
                <ListItemIcon sx={{ minWidth: 0, mr: isOpen ? 2 : 'auto', justifyContent: 'center' }}>
                  <Person />
                </ListItemIcon>
                {isOpen && <ListItemText primary="Profile" secondary="Settings & funds" primaryTypographyProps={{ fontWeight: 600 }} />}
              </ListItemButton>
            )}
          </NavLink>
        </ListItem>
      </List>
      <Box sx={{ p: 2 }}>
        <NYSEOpenIndicator />
      </Box>
    </Drawer>
  );
};

export default Sidebar;
