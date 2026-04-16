package com.example.demo.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.demo.entity.Device;
import com.example.demo.entity.DeviceDetail;
import com.example.demo.repository.DeviceRepository;
import com.example.demo.repository.DeviceDetailRepository;

@Controller
@RequestMapping("/devices")
public class DeviceController {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private DeviceDetailRepository deviceDetailRepository;

    // --- 1. Xem danh sách thiết bị ---
    @GetMapping("")
    public String viewDevices(Model model) {
        List<Device> listDevices = deviceRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        model.addAttribute("listDevices", listDevices);
        model.addAttribute("device", new Device());
        model.addAttribute("isEditing", false);
        return "devices";
    }

    // --- 2. Thêm thiết bị ---
    @PostMapping("/add")
    public String addDevice(@ModelAttribute Device device, RedirectAttributes redirectAttributes) {
        deviceRepository.save(device);
        redirectAttributes.addFlashAttribute("message", "Thiết bị đã được thêm thành công!");
        return "redirect:/devices";
    }

    // --- 3. Xóa thiết bị ---
    @GetMapping("/delete/{id}")
    public String deleteDevice(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        deviceRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Thiết bị đã được xóa!");
        return "redirect:/devices";
    }

    // --- 3.5 Sửa thiết bị (Hiển thị form edit) ---
    @GetMapping("/edit/{id}")
    public String editDevice(@PathVariable Long id, Model model) {
        Optional<Device> device = deviceRepository.findById(id);
        if (device.isPresent()) {
            List<Device> listDevices = deviceRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
            model.addAttribute("device", device.get());
            model.addAttribute("listDevices", listDevices);
            model.addAttribute("isEditing", true);
            return "devices";
        }
        return "redirect:/devices";
    }

    // --- 3.6 Cập nhật thiết bị ---
    @PostMapping("/update")
    public String updateDevice(@ModelAttribute Device device, RedirectAttributes redirectAttributes) {
        deviceRepository.save(device);
        redirectAttributes.addFlashAttribute("message", "Thiết bị đã được cập nhật thành công!");
        return "redirect:/devices";
    }

    // --- 4. Xem chi tiết thiết bị ---
    @GetMapping("/details/{id}")
    public String viewDeviceDetails(@PathVariable Long id, Model model) {
        Optional<Device> device = deviceRepository.findById(id);
        if (device.isPresent()) {
            model.addAttribute("device", device.get());
            DeviceDetail newDetail = new DeviceDetail();
            newDetail.setDevice(device.get());
            model.addAttribute("deviceDetail", newDetail);
            model.addAttribute("isEditing", false);
            return "device-details";
        }
        return "redirect:/devices";
    }

    // --- 5. Thêm chi tiết thiết bị ---
    @PostMapping("/details/add/{deviceId}")
    public String addDeviceDetail(@PathVariable Long deviceId, @ModelAttribute DeviceDetail deviceDetail, RedirectAttributes redirectAttributes) {
        Optional<Device> device = deviceRepository.findById(deviceId);
        if (device.isPresent()) {
            deviceDetail.setDevice(device.get());
            deviceDetailRepository.save(deviceDetail);
            redirectAttributes.addFlashAttribute("message", "Chi tiết thiết bị đã được thêm!");
        }
        return "redirect:/devices/details/" + deviceId;
    }

    // --- 6. Xóa chi tiết thiết bị ---
    @GetMapping("/details/delete/{detailId}/{deviceId}")
    public String deleteDeviceDetail(@PathVariable Long detailId, @PathVariable Long deviceId, RedirectAttributes redirectAttributes) {
        deviceDetailRepository.deleteById(detailId);
        redirectAttributes.addFlashAttribute("message", "Chi tiết đã được xóa!");
        return "redirect:/devices/details/" + deviceId;
    }

    // --- 7. Sửa chi tiết thiết bị (Hiển thị form edit) ---
    @GetMapping("/details/edit/{detailId}/{deviceId}")
    public String editDeviceDetail(@PathVariable Long detailId, @PathVariable Long deviceId, Model model) {
        Optional<Device> device = deviceRepository.findById(deviceId);
        Optional<DeviceDetail> detail = deviceDetailRepository.findById(detailId);
        if (device.isPresent() && detail.isPresent()) {
            model.addAttribute("device", device.get());
            model.addAttribute("deviceDetail", detail.get());
            model.addAttribute("isEditing", true);
            return "device-details";
        }
        return "redirect:/devices/details/" + deviceId;
    }

    // --- 8. Cập nhật chi tiết thiết bị ---
    @PostMapping("/details/update/{deviceId}")
    public String updateDeviceDetail(@PathVariable Long deviceId, @ModelAttribute DeviceDetail deviceDetail, RedirectAttributes redirectAttributes) {
        Optional<Device> device = deviceRepository.findById(deviceId);
        if (device.isPresent()) {
            deviceDetail.setDevice(device.get());
            deviceDetailRepository.save(deviceDetail);
            redirectAttributes.addFlashAttribute("message", "Chi tiết đã được cập nhật!");
        }
        return "redirect:/devices/details/" + deviceId;
    }
    }

