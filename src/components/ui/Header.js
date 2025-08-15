import React, { useState } from 'react';
import AppBar from '@mui/material/AppBar';
import Toolbar from '@mui/material/Toolbar';
import IconButton from '@mui/material/IconButton';
import Typography from '@mui/material/Typography';
import Avatar from '@mui/material/Avatar';
import Menu from '@mui/material/Menu';
import MenuItem from '@mui/material/MenuItem';
import Tooltip from '@mui/material/Tooltip';
import Stack from '@mui/material/Stack';
import Box from '@mui/material/Box';
import Divider from '@mui/material/Divider';
import { Settings } from '@mui/icons-material';

const Header = ({ sidebarOpen, setSidebarOpen }) => {
  const [anchorEl, setAnchorEl] = useState(null);
  const open = Boolean(anchorEl);

  return (
    <AppBar position="sticky" elevation={0} color="transparent" sx={{ borderBottom: (t) => `1px solid ${t.palette.divider}`, backdropFilter: 'blur(6px)' }}>
      <Toolbar sx={{ display: 'flex', justifyContent: 'space-between' }}>
        <Typography variant="h6" sx={{ fontWeight: 600 }}>ProTrade</Typography>

        <Stack direction="row" spacing={1} alignItems="center">
          <Tooltip title="Account">
            <IconButton onClick={(e) => setAnchorEl(e.currentTarget)} size="small" sx={{ ml: 1 }} aria-controls={open ? 'account-menu' : undefined} aria-haspopup="true" aria-expanded={open ? 'true' : undefined}>
              <Avatar alt="Bruce Wayne" sx={{ width: 32, height: 32 }}>BW</Avatar>
            </IconButton>
          </Tooltip>
        </Stack>
      </Toolbar>

      <Menu
        anchorEl={anchorEl}
        id="account-menu"
        open={open}
        onClose={() => setAnchorEl(null)}
        onClick={() => setAnchorEl(null)}
        PaperProps={{
          elevation: 0,
          sx: {
            overflow: 'visible',
            mt: 1.5,
            '&::before': {
              content: '""',
              display: 'block',
              position: 'absolute',
              top: 0,
              right: 14,
              width: 10,
              height: 10,
              bgcolor: 'background.paper',
              transform: 'translateY(-50%) rotate(45deg)',
              zIndex: 0,
            },
          },
        }}
        transformOrigin={{ horizontal: 'right', vertical: 'top' }}
        anchorOrigin={{ horizontal: 'right', vertical: 'bottom' }}
      >
        <Box sx={{ px: 2, py: 1.5 }}>
          <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>Bruce Wayne</Typography>
          <Typography variant="body2" color="text.secondary">bruce.wayne@protrade.com</Typography>
        </Box>
        <Divider />
        <MenuItem onClick={() => window.location.assign('/profile')}>
          <Avatar sx={{ width: 24, height: 24, mr: 1 }}>BW</Avatar> Profile
        </MenuItem>
        <MenuItem onClick={() => {}}>
          <Settings fontSize="small" sx={{ mr: 1 }} /> Settings
        </MenuItem>
      </Menu>
    </AppBar>
  );
};

export default Header;
