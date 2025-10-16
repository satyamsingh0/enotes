package com.enotes.api.service.impl;

import com.enotes.api.dto.NotesDto;
import com.enotes.api.dto.NotesResponse;
import com.enotes.api.entity.FileDetails;
import com.enotes.api.entity.Notes;
import com.enotes.api.exception.ResourceNotFoundException;
import com.enotes.api.repository.CategoryRepository;
import com.enotes.api.repository.FileRepository;
import com.enotes.api.repository.NotesRepository;
import com.enotes.api.service.NotesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.io.FilenameUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class NotesServiceImpl implements NotesService {
    @Autowired
    private NotesRepository notesRepository;
    @Autowired
    private ModelMapper mapper;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    private FileRepository fileRepository;
    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    public Boolean saveNotes(String notes, MultipartFile file) throws Exception{
        NotesDto notesDto = objectMapper.readValue(notes,NotesDto.class);
        //validation
        checkCategoryExist(notesDto.getCategory());
        Notes notesMap = mapper.map(notesDto,Notes.class);
        FileDetails fileDetails = saveFileDetails(file);
        if(!ObjectUtils.isEmpty(fileDetails)){
            notesMap.setFileDetails(fileDetails);
        }else {
            notesMap.setFileDetails(null);
        }
        Notes saveNotes = notesRepository.save(notesMap);
        if(!ObjectUtils.isEmpty(saveNotes)){
            return true;
        }
        return false;
    }

    private FileDetails saveFileDetails(MultipartFile file) throws IOException {
        if(!ObjectUtils.isEmpty(file) && !file.isEmpty()){
            String originalFileName = file.getOriginalFilename();
            String extension = FilenameUtils.getExtension(originalFileName);
            List<String> extentionsAllowed = Arrays.asList("xlsx","jpg","txt","pdf","png");
            if(!extentionsAllowed.contains(extension)){
                throw new IllegalArgumentException("Invalid extension uploaded.");
            }

            String randomString = UUID.randomUUID().toString();


            File saveFile = new File(uploadPath);
            if(!saveFile.exists()){
                saveFile.mkdir();
            }
            String storePath = uploadPath.concat(randomString);

            //upload file
            long upload = Files.copy(file.getInputStream(), Paths.get(storePath));
            if(upload!=0){
                FileDetails fileDetails = new FileDetails();
                fileDetails.setOriginalFileName(originalFileName);
                fileDetails.setDisplayFileName(getDisplayName(originalFileName));
                fileDetails.setUploadFileName(randomString+"."+extension);
                fileDetails.setFileSize(file.getSize());
                fileDetails.setPath(storePath);
                FileDetails savedFile = fileRepository.save(fileDetails);
                return savedFile;
            }
        }
        return null;
    }

    private String getDisplayName(String originalFileName) {
        String extension = FilenameUtils.getExtension(originalFileName);
        String fileName = FilenameUtils.removeExtension(originalFileName);

        if(fileName.length() > 8){
            fileName = fileName.substring(0,7);
        }
        fileName = fileName+"."+extension;
        return fileName;
    }

    private void checkCategoryExist(NotesDto.CategoryDto category) throws Exception {
        categoryRepository.findById(category.getId()).orElseThrow(()->new ResourceNotFoundException("Category is invalid"));

    }

    @Override
    public List<NotesDto> getAllNotes() {
        return notesRepository.findAll().stream()
                .map(notes -> mapper.map(notes,NotesDto.class)).toList();
    }

    @Override
    public byte[] downloadFile(FileDetails fileDetails) throws Exception {
        InputStream io = new FileInputStream(fileDetails.getPath());
        //if the file is still not found in the location, an exception for this has been made in globalExceptionHandler.
        return StreamUtils.copyToByteArray(io);
    }

    @Override
    public FileDetails getFileDetails(Integer id) throws Exception {
        FileDetails fileDetails = fileRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("File is not available"));
        return fileDetails;
    }

    @Override
    public NotesResponse getAllNotesByUser(Integer userId, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo,pageSize);
        Page<Notes> pageNotes = notesRepository.findByCreatedBy(userId,pageable);

        List<NotesDto> notesDtos = pageNotes.map(n->mapper.map(n, NotesDto.class)).toList();

        NotesResponse notesResponse = NotesResponse.builder()
                .notes(notesDtos)
                .pageNo(pageNotes.getNumber())
                .pageSize(pageNotes.getSize())
                .isFirst(pageNotes.isFirst())
                .isLast(pageNotes.isLast())
                .totalElements(pageNotes.getTotalElements())
                .totalPages(pageNotes.getTotalPages())
                .build();

        return notesResponse;
    }
}
